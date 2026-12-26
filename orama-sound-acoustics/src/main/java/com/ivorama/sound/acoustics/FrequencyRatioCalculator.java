package com.ivorama.sound.acoustics;
import com.ivorama.sound.core.Checks;

public final class FrequencyRatioCalculator {
    private FrequencyRatioCalculator() {}
    public static double ratio(double referenceHz,double otherHz) {
        Checks.positive("reference Hz",referenceHz);
        Checks.positive("other Hz",otherHz);
        return Checks.positive("frequency ratio",otherHz/referenceHz);
    }
    public static double cents(double ratio) {
        Checks.positive("ratio",ratio);
        return 1200*StrictMath.log(ratio)/StrictMath.log(2);
    }
    public static double deviationCents(double actual,double ideal) {
        return cents(actual)-cents(ideal);
    }
    public static double equalTemperamentRatio(int semitones) {
        Checks.range("semitones",semitones,-120,120);
        return StrictMath.pow(2,semitones/12.0);
    }
}
