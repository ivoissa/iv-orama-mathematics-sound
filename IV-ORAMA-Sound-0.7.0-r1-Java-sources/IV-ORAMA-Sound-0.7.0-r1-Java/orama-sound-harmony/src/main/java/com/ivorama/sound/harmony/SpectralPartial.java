package com.ivorama.sound.harmony;
import com.ivorama.sound.core.Checks;

/** Observed peak frequency and fraction of total non-DC power in its nonoverlapping local band. */
public record SpectralPartial(double frequencyHz,double powerFraction){
    public SpectralPartial{
        Checks.positive("frequencyHz",frequencyHz);Checks.positive("powerFraction",powerFraction);
        if(frequencyHz>192000)throw new IllegalArgumentException("frequency above supported spectral range");
        if(powerFraction>1)throw new IllegalArgumentException("powerFraction >1");
    }
}
