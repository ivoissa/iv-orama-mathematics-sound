package com.ivorama.sound.harmony;
import com.ivorama.sound.core.Checks;
import java.util.*;

/** Sethares-type pairwise kernel, normalized ORAMA proxy (not a calibrated perceptual scale). */
public final class RoughnessAnalyzer {
    private RoughnessAnalyzer(){}
    private static final double A=3.5,B=5.75;
    private static final double XMAX=StrictMath.log(B/A)/(B-A);
    private static final double MAX=StrictMath.exp(-A*XMAX)-StrictMath.exp(-B*XMAX);
    public record Pair(double lowerHz,double upperHz,double separationHz,double kernel,double amplitudeWeight){}
    public record Result(String status,int pairCount,Double normalizedWeightedKernel,Double amplitudePairWeight,Pair strongestWeightedPair){}
    public static double kernel(double f1,double f2){
        Checks.positive("f1",f1);Checks.positive("f2",f2);
        double lo=Math.min(f1,f2),hi=Math.max(f1,f2);
        double x=.24*(hi-lo)/(.0207*lo+18.96);
        return Math.max(0,Math.min(1,(StrictMath.exp(-A*x)-StrictMath.exp(-B*x))/MAX));
    }
    public static Result analyze(List<SpectralPartial> peaks){
        Objects.requireNonNull(peaks);if(peaks.size()>32)throw new IllegalArgumentException("too many peaks");
        if(peaks.size()<2)return new Result("INSUFFICIENT_PARTIALS",0,null,null,null);
        double totalPower=peaks.stream().mapToDouble(SpectralPartial::powerFraction).sum();
        if(totalPower>1+1e-10)throw new IllegalArgumentException("invalid total power");
        double weighted=0,weights=0,best=-1;Pair strongest=null;int pairs=0;
        for(int i=0;i<peaks.size();i++)for(int j=i+1;j<peaks.size();j++){
            var a=peaks.get(i);var b=peaks.get(j);
            double lo=Math.min(a.frequencyHz(),b.frequencyHz()),hi=Math.max(a.frequencyHz(),b.frequencyHz());
            double k=kernel(lo,hi),w=StrictMath.sqrt(a.powerFraction())*StrictMath.sqrt(b.powerFraction());
            weights+=w;weighted+=w*k;pairs++;
            if(w*k>best){best=w*k;strongest=new Pair(lo,hi,hi-lo,k,w);}
        }
        return new Result("EXPLORATORY_AGGREGATE_SPECTRUM",pairs,Math.max(0,Math.min(1,weighted/weights)),weights,strongest);
    }
}
