package com.ivorama.sound.experiment;
import com.ivorama.sound.core.PerceptionInfoConfig;
import com.ivorama.sound.acoustics.TemporalEnvelopeAnalyzer;
import com.ivorama.sound.spectral.MultiResolutionAnalyzer;
import com.ivorama.sound.harmony.*;
import com.ivorama.sound.entropy.*;
import java.util.*;
import java.util.stream.Collectors;

/** Additive research diagnostics. Never combines indicators into a quality/beauty score. */
public record PerceptionInfoReport(PerceptionInfoConfig config,HarmonicityAnalyzer.Result harmonicity,RoughnessAnalyzer.Result roughness,
    List<BeatingAnalyzer.Candidate> beating,SpectralBalanceAnalyzer.Result balance,InformationAnalyzer.Result information,int omittedPartialBlocks){
    public PerceptionInfoReport{beating=List.copyOf(beating);}
    public static PerceptionInfoReport analyze(PerceptionInfoConfig cfg,MultiResolutionAnalyzer.Result spectral,TemporalEnvelopeAnalyzer.Result temporal,int frames){
        var primary=spectral.primary();double bin=primary.binWidthHz();
        var peaks=primary.candidates().stream().filter(p->p.localPowerFraction()>0).map(p->new SpectralPartial(p.estimatedHz(),p.localPowerFraction())).collect(java.util.stream.Collectors.toList());
        int complete=frames/temporal.blockFrames();
        double[] rms=temporal.frames().stream().limit(complete).mapToDouble(TemporalEnvelopeAnalyzer.Frame::rms).toArray();
        return new PerceptionInfoReport(cfg,HarmonicityAnalyzer.analyze(peaks,bin,cfg),RoughnessAnalyzer.analyze(peaks),
            BeatingAnalyzer.analyze(peaks,cfg.beatMaxHz(),2*bin),SpectralBalanceAnalyzer.analyze(peaks),InformationAnalyzer.analyze(rms,cfg),temporal.frames().size()-complete);
    }
    private static String num(Double d){return d==null?"null":Double.toString(d);}
    private static String q(String s){return "\""+s+"\"";} // internal literal
    private static String pair(RoughnessAnalyzer.Pair p){return p==null?"null":"{\"lowerHz\":"+p.lowerHz()+",\"upperHz\":"+p.upperHz()+",\"separationHz\":"+p.separationHz()+",\"kernel\":"+p.kernel()+",\"amplitudeWeight\":"+p.amplitudeWeight()+"}";}
    public String toJson(){
        var c=config;var h=harmonicity;var r=roughness;var b=balance;var i=information;
        String matches=h.matches().stream().map(m->"{\"frequencyHz\":"+m.frequencyHz()+",\"harmonic\":"+m.harmonic()+",\"errorCents\":"+m.errorCents()+",\"powerFraction\":"+m.powerFraction()+"}").collect(Collectors.joining(","));
        String beats=beating.stream().map(p->"{\"lowerHz\":"+p.lowerHz()+",\"upperHz\":"+p.upperHz()+",\"differenceHz\":"+p.differenceHz()+",\"amplitudeContrastProxy\":"+p.amplitudeContrastProxy()+"}").collect(Collectors.joining(","));
        return "{\"status\":\"EXPERIMENTAL_NOT_OSCI\",\"config\":{\"minimumGridHz\":"+c.minimumGridHz()+",\"maximumGridHz\":"+c.maximumGridHz()+",\"maxHarmonic\":"+c.maxHarmonic()+",\"harmonicToleranceCents\":"+c.harmonicToleranceCents()+",\"beatMaxHz\":"+c.beatMaxHz()+",\"lowDb\":"+c.lowDb()+",\"mediumDb\":"+c.mediumDb()+",\"highDb\":"+c.highDb()+",\"shuffleTrials\":"+c.shuffleTrials()+",\"shuffleSeed\":"+c.shuffleSeed()+",\"maxInfoBlocks\":"+c.maxInfoBlocks()+"},\n"+
            "\"harmonicity\":{\"status\":"+q(h.status())+",\"partialCount\":"+h.partialCount()+",\"candidateCoverage\":"+h.candidateCoverage()+",\"gridHz\":"+num(h.gridHz())+",\"matchedCount\":"+h.matchedCount()+",\"fractionOfCandidatePowerMatched\":"+num(h.fractionOfCandidatePowerMatched())+",\"fractionOfTotalPowerMatched\":"+num(h.fractionOfTotalPowerMatched())+",\"fractionOfOtherCandidatePowerMatched\":"+num(h.fractionOfOtherCandidatePowerMatched())+",\"matches\":["+matches+"]},\n"+
            "\"roughness\":{\"status\":"+q(r.status())+",\"pairCount\":"+r.pairCount()+",\"normalizedWeightedKernel\":"+num(r.normalizedWeightedKernel())+",\"amplitudePairWeight\":"+num(r.amplitudePairWeight())+",\"strongestWeightedPair\":"+pair(r.strongestWeightedPair())+"},\n"+
            "\"beatingCandidates\":["+beats+"],\"balance\":{\"coverage\":"+b.coverage()+",\"centroidHz\":"+num(b.centroidHz())+",\"spreadHz\":"+num(b.spreadHz())+"},\n"+
            "\"information\":{\"status\":"+q(i.status())+",\"blocks\":"+i.blocks()+",\"omittedPartialBlocks\":"+omittedPartialBlocks+",\"states\":"+Arrays.toString(i.states())+",\"marginal\":"+marginal(i.marginal())+",\"graph\":"+graph(i.graph())+",\"markov\":"+markov(i.markov())+",\"controls\":"+controls(i.controls())+"}}";
    }
    private static String marginal(ShannonEntropy.Result m){return m==null?"null":"{\"count\":"+m.count()+",\"bits\":"+num(m.bits())+",\"normalized\":"+num(m.normalized())+"}";}
    private static String graph(TransitionGraph.Result g){return g==null?"null":"{\"visitCounts\":"+Arrays.toString(g.visitCounts())+",\"transitions\":"+Arrays.deepToString(g.transitions())+",\"transitionCount\":"+g.transitionCount()+",\"visitedStates\":"+g.visitedStates()+",\"directedEdges\":"+g.directedEdges()+",\"selfLoops\":"+g.selfLoops()+",\"stronglyConnectedComponents\":"+g.stronglyConnectedComponents()+",\"visitedDensity\":"+num(g.visitedDensity())+",\"reachableOrderedFraction\":"+num(g.reachableOrderedFraction())+"}";}
    private static String markov(MarkovChainEstimator.Result m){return m==null?"null":"{\"transitions\":"+m.transitions()+",\"probabilities\":"+Arrays.deepToString(m.probabilities())+",\"conditionalEntropyBits\":"+num(m.conditionalEntropyBits())+",\"conditionalEntropyNormalized\":"+num(m.conditionalEntropyNormalized())+",\"selfTransitionFraction\":"+num(m.selfTransitionFraction())+"}";}
    private static String controls(InformationAnalyzer.Controls t){return t==null?"null":"{\"trials\":"+t.trials()+",\"meanConditionalBits\":"+t.meanConditionalBits()+",\"q05\":"+t.q05()+",\"q95\":"+t.q95()+",\"lowerTailFraction\":"+t.lowerTailFraction()+"}";}
}
