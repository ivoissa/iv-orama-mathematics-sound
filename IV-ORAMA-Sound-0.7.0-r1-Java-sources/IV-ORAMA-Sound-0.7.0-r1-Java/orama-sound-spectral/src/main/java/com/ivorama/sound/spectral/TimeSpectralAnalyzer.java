package com.ivorama.sound.spectral;
import com.ivorama.sound.core.*;
import java.util.*;

/** Short-time analysis of existing PCM only. No synthesis or export. */
public final class TimeSpectralAnalyzer {
    private TimeSpectralAnalyzer(){}
    public record Frame(double startSeconds,double endSeconds,double nonDcPower,boolean active,Integer dominantBin,Double dominantHz,
                        Double centroidHz,Double spreadHz,Double entropyNormalized,Double fluxFromPrevious){}
    public record Result(String status,int fftSize,int hopSize,double binWidthHz,int totalFrames,int activeFrames,int omittedTailSamples,
        Double dominantMeanHz,Double dominantStdHz,Double centroidMeanHz,Double meanEntropy,Double meanFlux,Double maxFlux,
        int fluxPairs,List<Frame> frames){
        public Result{frames=List.copyOf(frames);}
    }
    public static Result analyze(short[][] samples,int sampleRate,DynamicsConfig cfg){
        Checks.range("sampleRate",sampleRate,1,384000);
        if(samples==null||samples.length<1||samples.length>8||samples[0]==null||samples[0].length<1)throw new IllegalArgumentException("empty PCM");
        int length=samples[0].length;for(short[] channel:samples)if(channel==null||channel.length!=length)throw new IllegalArgumentException("unaligned PCM");
        int n=cfg.stftSize(),hop=cfg.stftHop();double bin=(double)sampleRate/n;
        int count=length<n?0:1+(length-n)/hop,omitted=count==0?length:length-((count-1)*hop+n);
        if(count==0)return empty("NO_FULL_WINDOW",n,hop,bin,count,omitted);
        if(count>cfg.maxSpectralFrames()||(long)count*n*samples.length>64_000_000L)
            return empty("SPECTRAL_BUDGET_EXCEEDED",n,hop,bin,count,omitted);
        double[] win=new double[n],re=new double[n],im=new double[n],power=new double[n/2+1],previous=null;
        double energy=0,maxPower=0;
        for(int i=0;i<n;i++){win[i]=.5-.5*StrictMath.cos(2*StrictMath.PI*i/n);energy+=win[i]*win[i];}
        var raw=new ArrayList<Frame>();
        for(int frame=0;frame<count;frame++){
            int start=frame*hop;Arrays.fill(power,0);
            for(short[] channel:samples){
                for(int i=0;i<n;i++){re[i]=(channel[start+i]/32768.0)*win[i];im[i]=0;}
                Radix2Fft.forward(re,im);
                for(int k=1;k<power.length;k++){double p=(re[k]*re[k]+im[k]*im[k])/(n*energy);power[k]+=(k==n/2?1:2)*p/samples.length;}
            }
            var features=SpectralFrameFeatures.analyze(power,bin);double[] current=features.probabilities();
            Double flux=features.totalPower()>0&&previous!=null?SpectralFrameFeatures.flux(previous,current):null;
            previous=features.totalPower()>0?current:null;
            maxPower=Math.max(maxPower,features.totalPower());
            raw.add(new Frame(start/(double)sampleRate,(start+(long)n)/sampleRate,features.totalPower(),false,features.dominantBin(),features.dominantHz(),features.centroidHz(),features.spreadHz(),features.entropyNormalized(),flux));
        }
        double floor=maxPower*StrictMath.pow(10,cfg.activePowerFloorDb()/10);var out=new ArrayList<Frame>();
        int activeCount=0,fluxCount=0;double sum=0,squares=0,centroid=0,entropy=0,fluxSum=0,maxFlux=0;boolean prevActive=false;
        for(var f:raw){
            boolean active=f.nonDcPower()>0&&f.nonDcPower()>=floor;
            Double flux=active&&prevActive?f.fluxFromPrevious():null;
            if(active){activeCount++;sum+=f.dominantHz();squares+=f.dominantHz()*f.dominantHz();centroid+=f.centroidHz();entropy+=f.entropyNormalized();}
            if(flux!=null){fluxCount++;fluxSum+=flux;maxFlux=Math.max(maxFlux,flux);}
            out.add(new Frame(f.startSeconds(),f.endSeconds(),f.nonDcPower(),active,active?f.dominantBin():null,active?f.dominantHz():null,active?f.centroidHz():null,active?f.spreadHz():null,active?f.entropyNormalized():null,flux));
            prevActive=active;
        }
        if(activeCount==0)return new Result("NO_ACTIVE_SPECTRAL_FRAMES",n,hop,bin,count,0,omitted,null,null,null,null,null,null,0,out);
        double mean=sum/activeCount;
        return new Result("DESCRIPTIVE_STFT",n,hop,bin,count,activeCount,omitted,mean,StrictMath.sqrt(Math.max(0,squares/activeCount-mean*mean)),centroid/activeCount,entropy/activeCount,fluxCount==0?null:fluxSum/fluxCount,fluxCount==0?null:maxFlux,fluxCount,out);
    }
    private static Result empty(String status,int n,int hop,double bin,int count,int tail){
        return new Result(status,n,hop,bin,count,0,tail,null,null,null,null,null,null,0,List.of());
    }
}
