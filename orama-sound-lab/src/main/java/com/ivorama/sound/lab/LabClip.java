package com.ivorama.sound.lab;

import com.ivorama.sound.experiment.ExperimentReport;
import java.nio.file.Path;
import java.util.Objects;

/** Private, unchanged WAV copy plus analysis. The UI controls disclosure. */
public record LabClip(Path file,String label,ExperimentReport report) {
    public LabClip{
        Objects.requireNonNull(file);Objects.requireNonNull(label);Objects.requireNonNull(report);
        if(label.length()>160||label.isBlank())throw new IllegalArgumentException("Invalid label");
    }
}
