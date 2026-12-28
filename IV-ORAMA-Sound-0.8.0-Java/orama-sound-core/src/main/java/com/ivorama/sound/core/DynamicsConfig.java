package com.ivorama.sound.core;

/** Exploratory configuration for multiscale descriptors and short-time spectral analysis. */
public record DynamicsConfig(int higuchiMaxScale,int ordinalDimension,double ordinalTieTolerance,int recurrenceDimension,
    int recurrenceLag,int theilerWindow,double recurrenceRadius,int maxDynamicBlocks,int shuffleTrials,long shuffleSeed,
    int logisticBurnIn,int logisticIterations,int stftSize,int stftHop,double activePowerFloorDb,int maxSpectralFrames) {
    public DynamicsConfig{
        Checks.range("higuchiMaxScale",higuchiMaxScale,2,64);
        Checks.range("ordinalDimension",ordinalDimension,2,6);Checks.nonNegative("ordinalTieTolerance",ordinalTieTolerance);
        if(ordinalTieTolerance>0.01)throw new IllegalArgumentException("tie tolerance too large");
        Checks.range("recurrenceDimension",recurrenceDimension,2,8);Checks.range("recurrenceLag",recurrenceLag,1,16);
        Checks.range("theilerWindow",theilerWindow,0,100);Checks.positive("recurrenceRadius",recurrenceRadius);
        if(recurrenceRadius>1)throw new IllegalArgumentException("recurrence radius >1");
        Checks.range("maxDynamicBlocks",maxDynamicBlocks,32,2000);Checks.range("shuffleTrials",shuffleTrials,10,999);
        Checks.range("logisticBurnIn",logisticBurnIn,0,100000);Checks.range("logisticIterations",logisticIterations,10,1000000);
        Checks.range("stftSize",stftSize,64,32768);if((stftSize&(stftSize-1))!=0)throw new IllegalArgumentException("STFT must be power of two");
        Checks.range("stftHop",stftHop,stftSize/16,stftSize);Checks.finite("activePowerFloorDb",activePowerFloorDb);
        if(activePowerFloorDb< -120||activePowerFloorDb>0)throw new IllegalArgumentException("invalid power floor");
        Checks.range("maxSpectralFrames",maxSpectralFrames,1,10000);
        if((long)stftSize*maxSpectralFrames>64_000_000L)throw new IllegalArgumentException("STFT work budget");
        if((long)maxDynamicBlocks*shuffleTrials>1_000_000L)throw new IllegalArgumentException("shuffle work budget");
    }
    public static DynamicsConfig defaults(){return new DynamicsConfig(16,3,1e-12,3,1,2,.1,2000,199,113,1000,10000,8192,4096,-40,4000);}
}
