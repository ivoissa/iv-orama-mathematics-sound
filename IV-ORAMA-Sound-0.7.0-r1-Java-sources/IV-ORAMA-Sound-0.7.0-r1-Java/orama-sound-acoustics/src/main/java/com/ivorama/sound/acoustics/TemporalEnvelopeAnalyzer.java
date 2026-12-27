package com.ivorama.sound.acoustics;
import com.ivorama.sound.core.Checks;
import java.util.*;
/** Block RMS on recorded PCM, followed by a guarded log-linear local decay fit. */
public final class TemporalEnvelopeAnalyzer {
    private TemporalEnvelopeAnalyzer(){}
    public record Frame(double startSeconds,double endSeconds,double rms,Double rmsDbfs){}
    public record DecayFit(String status,int pointCount,Double startSeconds,Double endSeconds,
          Double lambdaCandidatePerSecond,Double acceptedLambdaPerSecond,Double rSquared,
          Double declineDb,Double timeConstantSeconds){}
    public record Result(int blockFrames,List<Frame> frames,int peakFrame,DecayFit decay){
        public Result{frames=List.copyOf(frames);}
    }
    public static Result analyze(short[][] samples,int sampleRate,double blockSeconds,double floorDb,
        double minimumDeclineDb,double minimumRSquared,int minimumPoints){
        Checks.range("sampleRate",sampleRate,1,384000);Checks.positive("blockSeconds",blockSeconds);
        Checks.finite("floorDb",floorDb);Checks.positive("minimumDeclineDb",minimumDeclineDb);
        Checks.finite("minimumRSquared",minimumRSquared);Checks.range("minimumPoints",minimumPoints,3,1000);
        if(floorDb>=0||floorDb< -120||minimumRSquared<0||minimumRSquared>1||minimumDeclineDb> -floorDb)
            throw new IllegalArgumentException("invalid decay thresholds");
        if(blockSeconds>10)throw new IllegalArgumentException("blockSeconds > 10");
        int block=(int)StrictMath.round(blockSeconds*sampleRate);
        if(block<1)throw new IllegalArgumentException("block shorter than one sample");
        if(samples==null||samples.length<1||samples.length>8||samples[0]==null||samples[0].length<1)
            throw new IllegalArgumentException("empty PCM");
        int length=samples[0].length;
        if((length+(long)block-1)/block>100000)throw new IllegalArgumentException("more than 100000 RMS blocks; increase block duration");
        for(short[] channel:samples)if(channel==null||channel.length!=length)throw new IllegalArgumentException("unaligned PCM");
        var frames=new ArrayList<Frame>();int peak=-1;double max=0;
        for(int start=0;start<length;){
            int end=(int)Math.min((long)length,(long)start+block); double sum=0;
            for(short[] channel:samples)for(int j=start;j<end;j++){double x=channel[j]/32768.;sum+=x*x;}
            double rms=StrictMath.sqrt(sum/((double)(end-start)*samples.length));
            frames.add(new Frame(start/(double)sampleRate,end/(double)sampleRate,rms,rms==0?null:20*StrictMath.log10(rms)));
            if(rms>max){max=rms;peak=frames.size()-1;}start=end;
        }
        return new Result(block,frames,peak,fit(frames,peak,max,floorDb,minimumDeclineDb,minimumRSquared,minimumPoints));
    }
    /** Fit only contiguous full blocks after the observed maximum and before threshold crossing. */
    private static DecayFit fit(List<Frame> frames,int peak,double max,double floorDb,double minDecline,double minR2,int minPoints){
        if(peak<0)return empty("SILENCE",0);
        double floor=max*StrictMath.pow(10,floorDb/20);
        var chosen=new ArrayList<Frame>();
        double duration=frames.get(0).endSeconds()-frames.get(0).startSeconds();
        for(int i=peak;i<frames.size();i++){
            Frame f=frames.get(i);
            if(f.rms()==0||f.rms()<floor||f.endSeconds()-f.startSeconds()<duration-1e-9)break;
            chosen.add(f);
        }
        if(chosen.size()<minPoints)return empty("INSUFFICIENT_CONTIGUOUS_BLOCKS",chosen.size());
        var first=chosen.get(0);var last=chosen.get(chosen.size()-1);
        double meanX=0,meanY=0;
        for(Frame f:chosen){meanX+=(f.startSeconds()+f.endSeconds())/2;meanY+=StrictMath.log(f.rms());}
        meanX/=chosen.size();meanY/=chosen.size();
        double xx=0,xy=0,yy=0;
        for(Frame f:chosen){double x=(f.startSeconds()+f.endSeconds())/2-meanX,y=StrictMath.log(f.rms())-meanY;xx+=x*x;xy+=x*y;yy+=y*y;}
        double slope=xy/xx;double lambda=-slope;double r2=yy==0?0:Math.min(1,Math.max(0,xy*xy/(xx*yy)));
        double decline=20*(StrictMath.log10(first.rms())-StrictMath.log10(last.rms()));
        String status=lambda<=0?"NON_DECAY":decline<minDecline?"DECLINE_TOO_SMALL":r2<minR2?"POOR_FIT":"ACCEPTED_LOCAL_FIT";
        boolean accepted=status.equals("ACCEPTED_LOCAL_FIT");
        return new DecayFit(status,chosen.size(),first.startSeconds(),last.endSeconds(),lambda,accepted?lambda:null,r2,decline,accepted?1/lambda:null);
    }
    private static DecayFit empty(String status,int count){return new DecayFit(status,count,null,null,null,null,null,null,null);}
}
