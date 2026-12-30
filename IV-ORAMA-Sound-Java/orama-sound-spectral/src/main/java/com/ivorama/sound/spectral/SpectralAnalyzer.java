package com.ivorama.sound.spectral;
import com.ivorama.sound.core.Checks;
import com.ivorama.sound.core.ExperimentConfig;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Averaged windowed relative spectral power across existing PCM channels. */
public final class SpectralAnalyzer {
    private SpectralAnalyzer() {}
    public record Peak(int bin,double frequencyHz,double fractionOfNonDcPower) {}
    public record Result(double binWidthHz,int windowsPerChannel,int omittedTailFrames,
                         boolean zeroPadded,List<Peak> peaks,double totalNonDcPower) {
        public Result { peaks=List.copyOf(peaks); }
    }
    /** Mean one-sided power bins; DC is excluded (bin zero = 0). */
    public record DetailedResult(Result summary,double[] powerBins) {
        public DetailedResult { powerBins=powerBins.clone(); }
        @Override public double[] powerBins(){return powerBins.clone();}
    }
    public static Result analyze(short[][] samples,int sampleRate,ExperimentConfig config) {
        return detailed(samples,sampleRate,config).summary();
    }
    public static DetailedResult detailed(short[][] samples,int sampleRate,ExperimentConfig config) {
        Checks.range("sample rate",sampleRate,1,384000);
        if(samples==null || samples.length<1 || samples.length>8 || samples[0]==null || samples[0].length==0)
            throw new IllegalArgumentException("nonempty aligned channels required");
        int length=samples[0].length;
        for(short[] channel:samples) if(channel==null || channel.length!=length) throw new IllegalArgumentException("unaligned channels");
        int n=config.fftSize(),hop=config.hopSize();
        int windows=length<n?1:1+(length-n)/hop;
        int omitted=length<n?0:length-((windows-1)*hop+n);
        double[] spectrum=new double[n/2+1],window=new double[n],re=new double[n],im=new double[n];
        double wEnergy=0;
        for(int i=0;i<n;i++){window[i]=0.5-0.5*StrictMath.cos(2*StrictMath.PI*i/n);wEnergy+=window[i]*window[i];}
        for(short[] channel:samples) for(int w=0;w<windows;w++){
            int start=w*hop,available=Math.min(n,length-start);
            for(int i=0;i<n;i++){
                re[i]=i<available?(channel[start+i]/32768.0)*window[i]:0;
                im[i]=0;
            }
            Radix2Fft.forward(re,im);
            for(int k=0;k<spectrum.length;k++){
                double p=(re[k]*re[k]+im[k]*im[k])/(n*wEnergy);
                spectrum[k]+=(k==0 || k==n/2?1:2)*p;
            }
        }
        double total=0,divisor=(double)windows*samples.length;
        for(int k=1;k<spectrum.length;k++){spectrum[k]/=divisor;total+=spectrum[k];}
        List<Peak> peaks=new ArrayList<>();
        if(total>0){
            for(int k=1;k<spectrum.length;k++){
                double left=k==1?0:spectrum[k-1],right=k==n/2?0:spectrum[k+1];
                if(spectrum[k]>0 && spectrum[k]>=left && spectrum[k]>right)
                    peaks.add(new Peak(k,k*(double)sampleRate/n,spectrum[k]/total));
            }
            peaks.sort(Comparator.comparingDouble(Peak::fractionOfNonDcPower).reversed().thenComparingInt(Peak::bin));
            if(peaks.size()>config.peakCount()) peaks=new ArrayList<>(peaks.subList(0,config.peakCount()));
        }
        spectrum[0]=0;
        return new DetailedResult(new Result((double)sampleRate/n,windows,omitted,length<n,peaks,total),spectrum);
    }
}
