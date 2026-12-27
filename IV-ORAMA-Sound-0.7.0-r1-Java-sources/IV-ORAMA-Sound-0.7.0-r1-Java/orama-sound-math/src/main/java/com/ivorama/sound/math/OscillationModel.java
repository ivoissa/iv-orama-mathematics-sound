package com.ivorama.sound.math;
import com.ivorama.sound.core.Checks;

/** Analytical properties only: no audio rendering. */
public record OscillationModel(double frequencyHz, double phaseRadians) {
    public OscillationModel {
        Checks.positive("frequency Hz", frequencyHz);
        Checks.finite("phase radians", phaseRadians);
        phaseRadians = StrictMath.IEEEremainder(phaseRadians, 2 * StrictMath.PI);
        Checks.positive("period seconds", 1/frequencyHz);
        Checks.positive("angular frequency rad/s", 2*StrictMath.PI*frequencyHz);
    }
    public double periodSeconds() { return 1/frequencyHz; }
    public double angularFrequency() { return 2*StrictMath.PI*frequencyHz; }
    public double phaseIncrement(double sampleRateHz) {
        Checks.belowNyquist(frequencyHz, sampleRateHz);
        return (frequencyHz/sampleRateHz)*2*StrictMath.PI;
    }
}
