package com.ivorama.sound.harmony;
import com.ivorama.sound.core.Checks;
import java.util.*;

/** Candidate difference frequencies only. Averaged spectra cannot establish simultaneous beating. */
public final class BeatingAnalyzer {
    private BeatingAnalyzer(){}
    public record Candidate(double lowerHz,double upperHz,double differenceHz,double amplitudeContrastProxy){}
    public static List<Candidate> analyze(List<SpectralPartial> peaks,double maximumDifferenceHz,double minimumDifferenceHz){
        Checks.positive("maximumDifferenceHz",maximumDifferenceHz);Checks.positive("minimumDifferenceHz",minimumDifferenceHz);
        if(peaks.size()>32)throw new IllegalArgumentException("too many peaks");
        var out=new ArrayList<Candidate>();
        for(int i=0;i<peaks.size();i++)for(int j=i+1;j<peaks.size();j++){
            var a=peaks.get(i);var b=peaks.get(j);
            double lo=Math.min(a.frequencyHz(),b.frequencyHz()),hi=Math.max(a.frequencyHz(),b.frequencyHz()),delta=hi-lo;
            if(delta>=minimumDifferenceHz&&delta<=maximumDifferenceHz){
                double aa=StrictMath.sqrt(a.powerFraction()),bb=StrictMath.sqrt(b.powerFraction());
                out.add(new Candidate(lo,hi,delta,2*Math.min(aa,bb)/(aa+bb)));
            }
        }
        return List.copyOf(out);
    }
}
