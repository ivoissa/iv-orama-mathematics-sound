package com.ivorama.sound.experiment;
import com.ivorama.sound.core.PatternConfig;
import com.ivorama.sound.pattern.*;
import com.ivorama.sound.acoustics.TemporalEnvelopeAnalyzer;
import com.ivorama.sound.harmony.PeakRelations;
import java.util.List;
import java.util.stream.Collectors;

/** Additive research report, independent of OSCI; no generated or reconstructed audio. */
public record PatternReport(PatternConfig config,RatioControlAnalyzer.Result ratios,
    SymmetryControlAnalyzer.Result symmetry,int omittedPartialBlocks,ZetaRealModel.Estimate zetaReference) {
    public static PatternReport analyze(PatternConfig cfg,List<PeakRelations.Relation> relations,
        TemporalEnvelopeAnalyzer.Result temporal,int recordingFrames){
        int complete=recordingFrames/temporal.blockFrames();
        double[] rms=temporal.frames().stream().limit(complete).mapToDouble(TemporalEnvelopeAnalyzer.Frame::rms).toArray();
        return new PatternReport(cfg,RatioControlAnalyzer.analyze(relations.stream().map(PeakRelations.Relation::ratioWithinOctave).collect(java.util.stream.Collectors.toList()),cfg),
            SymmetryControlAnalyzer.analyze(rms,cfg),temporal.frames().size()-complete,ZetaRealModel.estimate(2,cfg.zetaTerms()));
    }
    private static String num(Double d){return d==null?"null":Double.toString(d);}
    private static String q(String s){return "\""+s+"\"";} // internal literal only
    private static String stats(ControlStats s){
        return s==null?"null":"{\"validTrials\":"+s.validTrials()+",\"mean\":"+s.mean()+",\"q05\":"+s.q05()+",\"q95\":"+s.q95()+",\"tailFraction\":"+s.tailFraction()+"}";
    }
    public String toJson(){
        String studies=ratios.studies().stream().map(s->{
            String ref=s.references().stream().map(String::valueOf).collect(Collectors.joining(","));
            String hits=s.hits().stream().map(h->"{\"observedRatio\":"+h.observedRatio()+",\"nearestReference\":"+h.nearestReference()+",\"absoluteErrorCents\":"+h.absoluteErrorCents()+"}").collect(Collectors.joining(","));
            return "{\"model\":"+q(s.model())+",\"referenceCount\":"+s.references().size()+",\"references\":["+ref+"],\"hits\":["+hits+"],\"meanErrorCents\":"+num(s.meanErrorCents())+",\"controls\":"+stats(s.controls())+"}";
        }).collect(Collectors.joining(","));
        return "{\"status\":\"EXPERIMENTAL_NOT_OSCI\",\"config\":{\"fibonacciMaxIndex\":"+config.fibonacciMaxIndex()+",\"primeBound\":"+config.primeBound()+",\"controlTrials\":"+config.controlTrials()+",\"controlSeed\":"+config.controlSeed()+",\"symmetryMaxBlocks\":"+config.symmetryMaxBlocks()+",\"zetaTerms\":"+config.zetaTerms()+"},\n"+
            "\"ratioComparison\":{\"status\":"+q(ratios.status())+",\"observations\":"+ratios.observations()+",\"nullModel\":\"paired uniform cents on [1,2)\",\"studies\":["+studies+"]},\n"+
            "\"temporalSymmetry\":{\"status\":"+q(symmetry.status())+",\"blocks\":"+symmetry.blocks()+",\"omittedPartialBlocks\":"+omittedPartialBlocks+",\"score\":"+num(symmetry.score())+",\"contrast\":"+num(symmetry.contrast())+",\"nullModel\":\"shuffle the same full-block RMS values\",\"controls\":"+stats(symmetry.controls())+"},\n"+
            "\"zetaReference\":{\"acousticIndicator\":false,\"s\":"+zetaReference.s()+",\"terms\":"+zetaReference.terms()+",\"partialSum\":"+zetaReference.partialSum()+",\"theoreticalTailLower\":"+zetaReference.tailLower()+",\"theoreticalTailUpper\":"+zetaReference.tailUpper()+"}}";
    }
}
