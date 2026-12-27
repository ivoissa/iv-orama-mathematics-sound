package com.ivorama.sound.core;

public record ExperimentConfig(int fftSize, int hopSize, int peakCount, long maxWavBytes, long seed) {
    public ExperimentConfig {
        Checks.range("fftSize", fftSize, 64, 65536);
        if ((fftSize & (fftSize-1)) != 0) throw new IllegalArgumentException("fftSize must be a power of two");
        Checks.range("hopSize", hopSize, 1, fftSize);
        // Limit overlapping windows to prevent excessively expensive configurations.
        if (hopSize < fftSize/16) throw new IllegalArgumentException("hopSize must be >= fftSize/16");
        Checks.range("peakCount", peakCount, 1, 32);
        if (maxWavBytes < 44 || maxWavBytes > 64L*1024*1024)
            throw new IllegalArgumentException("maxWavBytes outside [44, 64 MiB]");
    }
    public static ExperimentConfig defaults() { return new ExperimentConfig(16384,8192,5,32L*1024*1024,42L); }
}
