package com.ivorama.sound.experiment;
import com.ivorama.sound.evaluation.HybridEvaluator;
import com.ivorama.sound.evaluation.HybridEvaluator.*;
import com.ivorama.sound.spectral.MultiResolutionAnalyzer;

/** Adapter: raw source evidence stays available in the prior report sections. */
public record HybridReport(Result result){
    public static HybridReport analyze(Profile profile,MultiResolutionAnalyzer.Result multi,PerceptionInfoReport info){
        var h=info.harmonicity();var r=info.roughness();
        double strongest=multi.primary().candidates().stream().mapToDouble(p->p.localPowerFraction()).max().orElse(0);
        double coverage=Math.min(1,h.candidateCoverage());
        double secondary=Math.max(0,coverage-strongest);
        var input=new Input(coverage,secondary,multi.primary().zeroPadded(),secondary==0?null:h.fractionOfOtherCandidatePowerMatched(),secondary==0?null:r.normalizedWeightedKernel());
        return new HybridReport(HybridEvaluator.evaluate(input,profile));
    }
    private static String component(Component c){
        return "{\"raw\":"+c.raw()+",\"oriented\":"+c.oriented()+",\"weight\":"+c.weight()+",\"status\":\""+c.status()+"\",\"weightedPoints\":"+c.weightedPoints()+"}";
    }
    public String toJson(){
        var x=result;var p=x.profile();var i=x.input();
        return "{\"profileId\":\"ACOUSTIC_TWO_FEATURE_V1\",\"status\":\"UNVALIDATED_EXPERIMENTAL_COMPOSITE\","
             +"\"profile\":{\"harmonicityWeight\":"+p.harmonicityWeight()+",\"smoothnessWeight\":"+p.smoothnessWeight()+",\"minimumCandidateCoverage\":"+p.minimumCandidateCoverage()+",\"minimumSecondaryPower\":"+p.minimumSecondaryPower()+"},"
             +"\"input\":{\"candidateCoverage\":"+i.candidateCoverage()+",\"secondaryPower\":"+i.secondaryPower()+",\"zeroPadded\":"+i.zeroPadded()+"},"
             +"\"harmonicityOutsideDominant\":"+component(x.harmonicity())+",\"inverseRoughness\":"+component(x.smoothness())+","
             +"\"availableWeight\":"+x.availableWeight()+",\"experimentalComposite\":"+x.experimentalComposite()+",\"minimumAcrossWeights\":"+x.minimumAcrossWeights()+",\"maximumAcrossWeights\":"+x.maximumAcrossWeights()+","
             +"\"withoutHarmonicity\":"+x.withoutHarmonicity()+",\"withoutSmoothness\":"+x.withoutSmoothness()+","
             +"\"notScored\":[\"ratioProximity\",\"envelope\",\"phi\",\"fibonacci\",\"primes\",\"zeta\",\"symmetry\",\"shannon\",\"graph\",\"markov\",\"fractal\",\"ordinalEntropy\",\"recurrence\",\"logisticReference\",\"stft\",\"beatingCandidates\",\"spectralBalance\"]}";
    }
}
