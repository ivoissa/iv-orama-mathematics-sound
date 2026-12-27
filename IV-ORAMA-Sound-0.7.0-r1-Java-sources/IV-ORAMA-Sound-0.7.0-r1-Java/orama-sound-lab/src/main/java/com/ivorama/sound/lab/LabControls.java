package com.ivorama.sound.lab;
import com.ivorama.sound.evaluation.HybridEvaluator;
import com.ivorama.sound.experiment.ExperimentReport;

/** Changes evaluation parameters only, never the WAV or raw descriptors. */
public final class LabControls {
    private LabControls(){}
    public static HybridEvaluator.Result reweight(ExperimentReport report,int harmonicityPercent){
        if(harmonicityPercent<5||harmonicityPercent>95)throw new IllegalArgumentException("Poids 5–95 %");
        var source=report.hybrid().result();
        return HybridEvaluator.evaluate(source.input(),new HybridEvaluator.Profile(harmonicityPercent/100.,source.profile().minimumCandidateCoverage(),source.profile().minimumSecondaryPower()));
    }
}
