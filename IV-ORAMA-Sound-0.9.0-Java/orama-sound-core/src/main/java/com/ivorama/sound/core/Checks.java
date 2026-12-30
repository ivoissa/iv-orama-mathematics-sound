package com.ivorama.sound.core;

public final class Checks {
    private Checks() {}
    public static double finite(String name, double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException(name + " must be finite");
        return value;
    }
    public static double positive(String name, double value) {
        if (finite(name, value) <= 0) throw new IllegalArgumentException(name + " must be positive");
        return value;
    }
    public static double nonNegative(String name, double value) {
        if (finite(name, value) < 0) throw new IllegalArgumentException(name + " must be nonnegative");
        return value;
    }
    public static int range(String name, int value, int min, int max) {
        if (value < min || value > max) throw new IllegalArgumentException(name + " outside [" + min + "," + max + "]");
        return value;
    }
    public static void belowNyquist(double frequency, double sampleRate) {
        positive("frequency Hz", frequency);
        positive("sample rate Hz", sampleRate);
        if (frequency >= sampleRate / 2) throw new IllegalArgumentException("frequency must be strictly below Nyquist");
    }
}
