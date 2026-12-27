package com.ivorama.sound.harmony;
import com.ivorama.sound.acoustics.FrequencyRatioCalculator;
import com.ivorama.sound.core.Checks;
import java.util.*;

/** Ordered frequency ratios relative to a reference observed peak; not a fundamental estimator. */
public final class PeakRelations{
    private PeakRelations(){}
    public record Relation(double referenceHz,double otherHz,double orderedRatio,int removedOctaves,
        double ratioWithinOctave,int numerator,int denominator,double signedErrorCents,double rationalProxy){}
    public static List<Relation> describe(double referenceHz,List<Double> otherFrequencies,int maxTerm,double toleranceCents){
        Checks.positive("referenceHz",referenceHz);
        var out=new ArrayList<Relation>();
        for(double other:otherFrequencies){
            Checks.positive("otherHz",other);
            double ratio=FrequencyRatioCalculator.ratio(Math.min(referenceHz,other),Math.max(referenceHz,other));
            int octaves=0;double folded=ratio;
            while(folded>2){folded/=2;octaves++;}
            var r=ConsonanceEvaluator.evaluate(folded,maxTerm,toleranceCents);
            out.add(new Relation(referenceHz,other,ratio,octaves,folded,r.numerator(),r.denominator(),r.signedErrorCents(),r.score()));
        }
        return List.copyOf(out);
    }
}
