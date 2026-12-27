package com.ivorama.sound.core;

/** Version 2 analysis controls, independent of the legacy FFT configuration. */
public record AdvancedConfig(double rmsBlockSeconds,double decayFloorDb,double minimumDeclineDb,
    double minimumRSquared,int minimumPoints,double peakThresholdDb,int minimumSeparationBins) {
    public AdvancedConfig{
        Checks.finite("rmsBlockSeconds",rmsBlockSeconds);
        if(rmsBlockSeconds<0.02||rmsBlockSeconds>10)throw new IllegalArgumentException("rmsBlockSeconds outside [0.02,10]");
        Checks.finite("decayFloorDb",decayFloorDb);Checks.positive("minimumDeclineDb",minimumDeclineDb);
        Checks.finite("minimumRSquared",minimumRSquared);
        if(decayFloorDb< -120||decayFloorDb>=0||minimumDeclineDb> -decayFloorDb||minimumRSquared<0||minimumRSquared>1)
            throw new IllegalArgumentException("invalid decay thresholds");
        Checks.range("minimumPoints",minimumPoints,3,1000);Checks.finite("peakThresholdDb",peakThresholdDb);
        if(peakThresholdDb< -120||peakThresholdDb>0)throw new IllegalArgumentException("invalid peak threshold");
        Checks.range("minimumSeparationBins",minimumSeparationBins,5,64);
    }
    public static AdvancedConfig defaults(){return new AdvancedConfig(.1,-35,10,.85,6,-40,5);}
}
