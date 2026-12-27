package com.ivorama.sound.experiment;
import com.ivorama.sound.core.DynamicsConfig;
import com.ivorama.sound.acoustics.TemporalEnvelopeAnalyzer;
import com.ivorama.sound.pattern.*;
import com.ivorama.sound.spectral.TimeSpectralAnalyzer;
import java.util.stream.Collectors;

/** Additive dynamics diagnostics, deliberately separate from any perceptual score. */
public record DynamicsReport(DynamicsConfig config,DynamicsStudy.Result dynamics,int omittedPartialRmsBlocks,TimeSpectralAnalyzer.Result stft){
    public static DynamicsReport analyze(DynamicsConfig cfg,TemporalEnvelopeAnalyzer.Result temporal,int frames,short[][] pcm,int rate){
        int complete=frames/temporal.blockFrames();
        double[] rms=temporal.frames().stream().limit(complete).mapToDouble(TemporalEnvelopeAnalyzer.Frame::rms).toArray();
        return new DynamicsReport(cfg,DynamicsStudy.analyze(rms,cfg),temporal.frames().size()-complete,TimeSpectralAnalyzer.analyze(pcm,rate,cfg));
    }
    private static String num(Number n){return n==null?"null":n.toString();}
    private static String q(String s){return "\""+s+"\"";}
    private static String stats(ControlStats s){return s==null?"null":"{\"validTrials\":"+s.validTrials()+",\"mean\":"+s.mean()+",\"q05\":"+s.q05()+",\"q95\":"+s.q95()+",\"lowerTailFraction\":"+s.tailFraction()+"}";}
    private static String higuchi(HiguchiFractalAnalyzer.Result h){return h==null?"null":"{\"status\":"+q(h.status())+",\"samples\":"+h.samples()+",\"maxScaleUsed\":"+h.maxScaleUsed()+",\"dimensionEstimate\":"+num(h.dimensionEstimate())+",\"rSquared\":"+num(h.rSquared())+",\"scales\":["+h.scales().stream().map(s->"{\"k\":"+s.k()+",\"meanLength\":"+s.meanLength()+"}").collect(Collectors.joining(","))+"]}";}
    private static String ordinal(OrdinalPatternAnalyzer.Result o){return o==null?"null":"{\"status\":"+q(o.status())+",\"windows\":"+o.windows()+",\"validWindows\":"+o.validWindows()+",\"tiedWindows\":"+o.tiedWindows()+",\"bits\":"+num(o.bits())+",\"normalized\":"+num(o.normalized())+"}";}
    private static String recurrence(RecurrenceAnalyzer.Result r){return r==null?"null":"{\"status\":"+q(r.status())+",\"vectors\":"+r.vectors()+",\"eligiblePairs\":"+r.eligiblePairs()+",\"recurrentPairs\":"+r.recurrentPairs()+",\"diagonalLinePoints\":"+r.diagonalLinePoints()+",\"recurrenceRate\":"+num(r.recurrenceRate())+",\"diagonalFraction\":"+num(r.diagonalFraction())+"}";}
    public String toJson(){
        var c=config;var d=dynamics;var s=stft;
        String refs=d.logisticReferences().stream().map(r->"{\"parameter\":"+r.parameter()+",\"initialState\":"+r.initialState()+",\"burnIn\":"+r.burnIn()+",\"iterations\":"+r.iterations()+",\"status\":"+q(r.status())+",\"lyapunovEstimate\":"+num(r.lyapunovEstimate())+"}").collect(Collectors.joining(","));
        String frames=s.frames().stream().map(f->"{\"startSeconds\":"+f.startSeconds()+",\"endSeconds\":"+f.endSeconds()+",\"nonDcPower\":"+f.nonDcPower()+",\"active\":"+f.active()+",\"dominantBin\":"+num(f.dominantBin())+",\"dominantHz\":"+num(f.dominantHz())+",\"centroidHz\":"+num(f.centroidHz())+",\"spreadHz\":"+num(f.spreadHz())+",\"entropyNormalized\":"+num(f.entropyNormalized())+",\"fluxFromPrevious\":"+num(f.fluxFromPrevious())+"}").collect(Collectors.joining(","));
        return "{\"status\":\"EXPERIMENTAL_NOT_OSCI\",\"config\":{\"higuchiMaxScale\":"+c.higuchiMaxScale()+",\"ordinalDimension\":"+c.ordinalDimension()+",\"ordinalTieTolerance\":"+c.ordinalTieTolerance()+",\"recurrenceDimension\":"+c.recurrenceDimension()+",\"recurrenceLag\":"+c.recurrenceLag()+",\"theilerWindow\":"+c.theilerWindow()+",\"recurrenceRadius\":"+c.recurrenceRadius()+",\"maxDynamicBlocks\":"+c.maxDynamicBlocks()+",\"shuffleTrials\":"+c.shuffleTrials()+",\"shuffleSeed\":"+c.shuffleSeed()+",\"logisticBurnIn\":"+c.logisticBurnIn()+",\"logisticIterations\":"+c.logisticIterations()+",\"stftSize\":"+c.stftSize()+",\"stftHop\":"+c.stftHop()+",\"activePowerFloorDb\":"+c.activePowerFloorDb()+",\"maxSpectralFrames\":"+c.maxSpectralFrames()+"},\n"+
            "\"rmsDynamics\":{\"status\":"+q(d.status())+",\"blocks\":"+d.blocks()+",\"omittedPartialRmsBlocks\":"+omittedPartialRmsBlocks+",\"higuchi\":"+higuchi(d.higuchi())+",\"ordinal\":"+ordinal(d.ordinal())+",\"recurrence\":"+recurrence(d.recurrence())+",\"higuchiShuffled\":"+stats(d.higuchiShuffled())+",\"ordinalShuffled\":"+stats(d.ordinalShuffled())+"},\n"+
            "\"logisticReferences\":["+refs+"],\n"+
            "\"stft\":{\"status\":"+q(s.status())+",\"fftSize\":"+s.fftSize()+",\"hopSize\":"+s.hopSize()+",\"binWidthHz\":"+s.binWidthHz()+",\"totalFrames\":"+s.totalFrames()+",\"activeFrames\":"+s.activeFrames()+",\"omittedTailSamples\":"+s.omittedTailSamples()+",\"dominantMeanHz\":"+num(s.dominantMeanHz())+",\"dominantStdHz\":"+num(s.dominantStdHz())+",\"centroidMeanHz\":"+num(s.centroidMeanHz())+",\"meanEntropy\":"+num(s.meanEntropy())+",\"meanFlux\":"+num(s.meanFlux())+",\"maxFlux\":"+num(s.maxFlux())+",\"fluxPairs\":"+s.fluxPairs()+",\"frames\":["+frames+"]}}";
    }
}
