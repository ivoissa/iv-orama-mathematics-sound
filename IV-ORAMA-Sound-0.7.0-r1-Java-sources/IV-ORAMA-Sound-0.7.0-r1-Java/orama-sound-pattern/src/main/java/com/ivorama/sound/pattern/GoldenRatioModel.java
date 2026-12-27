package com.ivorama.sound.pattern;
import com.ivorama.sound.core.Checks;

public final class GoldenRatioModel {
    private GoldenRatioModel(){}
    public static final double PHI=(1+StrictMath.sqrt(5))/2;
    public static double sectionFraction(){return 1/PHI;}
    /** Signed distance in cents between two positive ratios, invariant to frequency units. */
    public static double signedDistanceCents(double observed,double reference){
        Checks.positive("observed",observed);Checks.positive("reference",reference);
        return (StrictMath.log(observed)-StrictMath.log(reference))*1200/StrictMath.log(2);
    }
}
