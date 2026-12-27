package com.ivorama.sound.spectral;
import com.ivorama.sound.core.*;
import java.util.*;

/** Cross-check the dominant peak at adjacent FFT sizes, preserving the legacy base spectrum. */
public final class MultiResolutionAnalyzer {
    private MultiResolutionAnalyzer(){}
    public record Scale(int fftSize,int hopSize,double binWidthHz,int windowsPerChannel,
        boolean zeroPadded,List<PeakRefiner.Candidate> candidates){
        public Scale{candidates=List.copyOf(candidates);}
    }
    public record Stability(String status,int comparableScales,Double spreadHz,Double toleranceHz){}
    public record Result(SpectralAnalyzer.Result base,List<Scale> scales,Stability stability){
        public Result{scales=List.copyOf(scales);}
        public Scale primary(){return scales.stream().filter(s->s.binWidthHz()==base.binWidthHz()).findFirst().orElseThrow();}
    }
    public static Result analyze(short[][] samples,int rate,ExperimentConfig cfg,AdvancedConfig advanced){
        var sizes=new TreeSet<Integer>();
        sizes.add(cfg.fftSize());
        if(cfg.fftSize()>64)sizes.add(cfg.fftSize()/2);
        if(cfg.fftSize()<65536)sizes.add(cfg.fftSize()*2);
        var scales=new ArrayList<Scale>();SpectralAnalyzer.Result base=null;
        for(int size:sizes){
            int hop=size==cfg.fftSize()?cfg.hopSize():Math.max(size/16,(int)Math.round(size*(double)cfg.hopSize()/cfg.fftSize()));
            var scaleConfig=new ExperimentConfig(size,hop,cfg.peakCount(),cfg.maxWavBytes(),cfg.seed());
            var d=SpectralAnalyzer.detailed(samples,rate,scaleConfig);
            if(size==cfg.fftSize())base=d.summary();
            var candidates=PeakRefiner.refine(d.powerBins(),d.summary().binWidthHz(),cfg.peakCount(),advanced.peakThresholdDb(),advanced.minimumSeparationBins());
            scales.add(new Scale(size,hop,d.summary().binWidthHz(),d.summary().windowsPerChannel(),d.summary().zeroPadded(),candidates));
        }
        return new Result(Objects.requireNonNull(base),scales,stability(scales));
    }
    public static Stability stability(List<Scale> scales){
        double min=Double.POSITIVE_INFINITY,max=0,tolerance=0;int count=0;
        for(Scale s:scales){
            if(s.zeroPadded()||s.candidates().isEmpty())continue;
            double f=s.candidates().get(0).estimatedHz();
            min=Math.min(min,f);max=Math.max(max,f);tolerance=Math.max(tolerance,s.binWidthHz());count++;
        }
        if(count<2)return new Stability("INSUFFICIENT_COMPARABLE_SCALES",count,null,null);
        double spread=max-min;
        return new Stability(count!=scales.size()?"PARTIAL_COMPARISON":spread<=tolerance?"CONSISTENT_WITH_BIN_TOLERANCE":"INCONSISTENT_OR_DIFFERENT_DOMINANT_PEAK",count,spread,tolerance);
    }
}
