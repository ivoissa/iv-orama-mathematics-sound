package com.ivorama.sound.core;

/** Exploratory settings, no calibrated perceptual weights. */
public record PerceptionInfoConfig(double minimumGridHz,double maximumGridHz,int maxHarmonic,
    double harmonicToleranceCents,double beatMaxHz,double lowDb,double mediumDb,double highDb,
    int shuffleTrials,long shuffleSeed,int maxInfoBlocks) {
    public PerceptionInfoConfig{
        Checks.positive("minimumGridHz",minimumGridHz);Checks.positive("maximumGridHz",maximumGridHz);
        if(minimumGridHz<10||maximumGridHz>10000||minimumGridHz>maximumGridHz)throw new IllegalArgumentException("grid range outside [10,10000]");
        Checks.range("maxHarmonic",maxHarmonic,2,64);Checks.positive("harmonicToleranceCents",harmonicToleranceCents);
        if(harmonicToleranceCents>100)throw new IllegalArgumentException("tolerance >100 cents");
        Checks.positive("beatMaxHz",beatMaxHz);if(beatMaxHz>100)throw new IllegalArgumentException("beatMaxHz >100");
        Checks.finite("lowDb",lowDb);Checks.finite("mediumDb",mediumDb);Checks.finite("highDb",highDb);
        if(lowDb< -120||!(lowDb<mediumDb&&mediumDb<highDb&&highDb<0))throw new IllegalArgumentException("invalid ordered state thresholds");
        Checks.range("shuffleTrials",shuffleTrials,10,2000);Checks.range("maxInfoBlocks",maxInfoBlocks,2,100000);
        if((long)shuffleTrials*maxInfoBlocks>10000000)throw new IllegalArgumentException("information control budget exceeds 10M block visits");
    }
    public static PerceptionInfoConfig defaults(){return new PerceptionInfoConfig(50,2000,16,20,20,-40,-20,-6,199,97,10000);}
}
