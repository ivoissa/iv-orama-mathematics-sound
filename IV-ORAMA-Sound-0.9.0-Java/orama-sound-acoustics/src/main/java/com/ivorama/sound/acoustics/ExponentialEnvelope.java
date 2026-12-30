package com.ivorama.sound.acoustics;
import com.ivorama.sound.core.Checks;

/** Exponential decay descriptor, lambda in reciprocal seconds. */
public record ExponentialEnvelope(double initialAmplitude,double lambda) {
    public ExponentialEnvelope {
        Checks.nonNegative("initial amplitude",initialAmplitude);
        Checks.nonNegative("lambda",lambda);
    }
    public double amplitudeAt(double seconds) {
        Checks.nonNegative("seconds",seconds);
        return initialAmplitude*StrictMath.exp(-lambda*seconds);
    }
    /** Returns the decay constant inferred from two positive measured amplitudes. */
    public static double estimateLambda(double first,double second,double deltaSeconds) {
        Checks.positive("first amplitude",first); Checks.positive("second amplitude",second);
        Checks.positive("delta seconds",deltaSeconds);
        if (second>first) throw new IllegalArgumentException("not a decay");
        return Checks.nonNegative("estimated lambda",(StrictMath.log(first)-StrictMath.log(second))/deltaSeconds);
    }
}
