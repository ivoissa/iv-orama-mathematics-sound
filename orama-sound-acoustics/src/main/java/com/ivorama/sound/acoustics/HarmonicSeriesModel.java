package com.ivorama.sound.acoustics;
import com.ivorama.sound.core.Checks;
import java.util.ArrayList;
import java.util.List;

/** Analytical partial descriptors, never an audio renderer. */
public final class HarmonicSeriesModel {
    private HarmonicSeriesModel() {}
    public record Partial(int order,double frequencyHz,double relativeAmplitude) {}
    public static List<Partial> describe(double fundamentalHz,int count,double alpha,double sampleRateHz) {
        Checks.belowNyquist(fundamentalHz,sampleRateHz);
        Checks.range("partial count",count,1,4096);
        Checks.nonNegative("alpha",alpha);
        var out = new ArrayList<Partial>(count);
        for (int n=1;n<=count;n++) {
            double f = fundamentalHz*n;
            Checks.belowNyquist(f,sampleRateHz); // fail rather than silently alias/omit
            out.add(new Partial(n,f,StrictMath.pow(n,-alpha)));
        }
        return List.copyOf(out);
    }
}
