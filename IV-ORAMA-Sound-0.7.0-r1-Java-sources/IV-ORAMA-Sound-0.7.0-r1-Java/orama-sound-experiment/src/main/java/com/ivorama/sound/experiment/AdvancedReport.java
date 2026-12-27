package com.ivorama.sound.experiment;
import com.ivorama.sound.core.AdvancedConfig;
import com.ivorama.sound.acoustics.TemporalEnvelopeAnalyzer;
import com.ivorama.sound.spectral.*;
import com.ivorama.sound.harmony.PeakRelations;
import java.util.*;
import java.util.stream.Collectors;

/** Versioned additive analysis report; the legacy base measurements are retained separately. */
public record AdvancedReport(AdvancedConfig config,TemporalEnvelopeAnalyzer.Result temporal,
    MultiResolutionAnalyzer.Result spectral,List<PeakRelations.Relation> relations){
    public AdvancedReport{relations=List.copyOf(relations);}
    private static String num(Double v){return v==null?"null":Double.toString(v);}
    private static String q(String s){return "\""+s+"\"";} // internal enum-like literals only
    public String toJson(){
        var c=config;var d=temporal.decay();var s=spectral.stability();
        String frames=temporal.frames().stream().map(f->"{\"startSeconds\":"+f.startSeconds()+",\"endSeconds\":"+f.endSeconds()+",\"rms\":"+f.rms()+",\"rmsDbfs\":"+num(f.rmsDbfs())+"}").collect(Collectors.joining(","));
        String scales=spectral.scales().stream().map(x->{
            String candidates=x.candidates().stream().map(p->"{\"bin\":"+p.bin()+",\"binCenterHz\":"+p.binCenterHz()+",\"estimatedHz\":"+p.estimatedHz()+",\"offsetBins\":"+p.offsetBins()+",\"interpolated\":"+p.interpolated()+",\"relativePeakPowerDb\":"+p.relativePeakPowerDb()+",\"localPowerFraction\":"+p.localPowerFraction()+"}").collect(Collectors.joining(","));
            return "{\"fftSize\":"+x.fftSize()+",\"hopSize\":"+x.hopSize()+",\"binWidthHz\":"+x.binWidthHz()+",\"windowsPerChannel\":"+x.windowsPerChannel()+",\"zeroPadded\":"+x.zeroPadded()+",\"candidates\":["+candidates+"]}";
        }).collect(Collectors.joining(","));
        String pairs=relations.stream().map(r->"{\"referenceHz\":"+r.referenceHz()+",\"otherHz\":"+r.otherHz()+",\"orderedRatio\":"+r.orderedRatio()+",\"removedOctaves\":"+r.removedOctaves()+",\"ratioWithinOctave\":"+r.ratioWithinOctave()+",\"numerator\":"+r.numerator()+",\"denominator\":"+r.denominator()+",\"signedErrorCents\":"+r.signedErrorCents()+",\"rationalProxy\":"+r.rationalProxy()+"}").collect(Collectors.joining(","));
        return "{\"config\":{\"rmsBlockSeconds\":"+c.rmsBlockSeconds()+",\"decayFloorDb\":"+c.decayFloorDb()+",\"minimumDeclineDb\":"+c.minimumDeclineDb()+",\"minimumRSquared\":"+c.minimumRSquared()+",\"minimumPoints\":"+c.minimumPoints()+",\"peakThresholdDb\":"+c.peakThresholdDb()+",\"minimumSeparationBins\":"+c.minimumSeparationBins()+"},\n"+
          "\"temporal\":{\"blockFrames\":"+temporal.blockFrames()+",\"peakFrame\":"+temporal.peakFrame()+",\"frames\":["+frames+"],\"decay\":{\"status\":"+q(d.status())+",\"pointCount\":"+d.pointCount()+",\"startSeconds\":"+num(d.startSeconds())+",\"endSeconds\":"+num(d.endSeconds())+",\"lambdaCandidatePerSecond\":"+num(d.lambdaCandidatePerSecond())+",\"acceptedLambdaPerSecond\":"+num(d.acceptedLambdaPerSecond())+",\"rSquared\":"+num(d.rSquared())+",\"declineDb\":"+num(d.declineDb())+",\"timeConstantSeconds\":"+num(d.timeConstantSeconds())+"}},\n"+
          "\"multiResolution\":{\"scales\":["+scales+"],\"dominantStability\":{\"status\":"+q(s.status())+",\"comparableScales\":"+s.comparableScales()+",\"spreadHz\":"+num(s.spreadHz())+",\"toleranceHz\":"+num(s.toleranceHz())+"}},\n"+
          "\"peakRelations\":{\"referencePolicy\":\"strongest observed peak, not fundamental\",\"maxRationalTerm\":16,\"toleranceCents\":10,\"relations\":["+pairs+"]}}";
    }
}
