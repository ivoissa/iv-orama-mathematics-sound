package com.ivorama.sound.experiment;

import com.ivorama.sound.core.*;
import com.ivorama.sound.math.*;
import com.ivorama.sound.acoustics.*;
import com.ivorama.sound.harmony.*;
import com.ivorama.sound.spectral.*;
import com.ivorama.sound.pattern.*;
import com.ivorama.sound.entropy.*;
import com.ivorama.sound.evaluation.HybridEvaluator;
import com.ivorama.sound.evaluation.HybridEvaluator.*;
import java.math.BigInteger;
import java.util.*;
import java.io.IOException;
import java.nio.file.*;

/** Same checks run offline and through the JUnit dynamic-test adapter. */
public final class ValidationSuite {
    @FunctionalInterface public interface Check { void run() throws Exception; }
    public record Case(String name,Check check) {}
    private ValidationSuite(){}
    private static void close(double got,double expected,double tolerance){
        if(!Double.isFinite(got)||Math.abs(got-expected)>tolerance)
            throw new AssertionError("Expected "+expected+" +/- "+tolerance+", got "+got);
    }
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    private static void rejects(Class<? extends Throwable> type,Check action)throws Exception{
        try{action.run();}catch(Throwable e){if(type.isInstance(e))return;throw new AssertionError("Wrong rejection type",e);}
        throw new AssertionError("Expected "+type.getSimpleName());
    }
    private static Path root(){
        Path p=Path.of("").toAbsolutePath().normalize();
        while(p!=null){if(Files.isRegularFile(p.resolve("config/experiment.yml"))) return p;p=p.getParent();}
        throw new IllegalStateException("root not found");
    }
    private static Path fixture(String kind){return root().resolve("data/reference/ORAMA-Bol-Tibetain-"+kind+"-IA.wav");}
    private static final Map<String,ExperimentReport> fixtureReports=new HashMap<>();
    private static synchronized ExperimentReport report(String kind)throws IOException{
        var cached=fixtureReports.get(kind);if(cached!=null)return cached;
        var result=ExperimentRunner.analyze(fixture(kind),ExperimentConfig.defaults());fixtureReports.put(kind,result);return result;
    }
    public static List<Case> cases(){
        var legacy=List.of(
            new Case("oscillation.period",()->close(new OscillationModel(440,0).periodSeconds(),1.0/440,1e-15)),
            new Case("oscillation.angular-frequency",()->close(new OscillationModel(1,0).angularFrequency(),2*Math.PI,1e-14)),
            new Case("oscillation.phase-wrap",()->close(new OscillationModel(440,2*Math.PI+0.25).phaseRadians(),0.25,1e-14)),
            new Case("oscillation.phase-increment",()->close(new OscillationModel(12000,0).phaseIncrement(48000),Math.PI/2,1e-14)),
            new Case("oscillation.invalid",()->{for(double f:new double[]{0,-1,Double.NaN,Double.POSITIVE_INFINITY})rejects(IllegalArgumentException.class,()->new OscillationModel(f,0));rejects(IllegalArgumentException.class,()->new OscillationModel(440,Double.NaN));}),
            new Case("oscillation.nyquist",()->rejects(IllegalArgumentException.class,()->new OscillationModel(24000,0).phaseIncrement(48000))),
            new Case("ratio.octave",()->{close(FrequencyRatioCalculator.ratio(220,440),2,0);close(FrequencyRatioCalculator.cents(2),1200,1e-12);}),
            new Case("ratio.fifth",()->close(FrequencyRatioCalculator.ratio(200,300),1.5,0)),
            new Case("ratio.tempered",()->{close(FrequencyRatioCalculator.equalTemperamentRatio(12),2,0);close(FrequencyRatioCalculator.equalTemperamentRatio(-12),.5,0);}),
            new Case("ratio.cent-deviation",()->close(FrequencyRatioCalculator.deviationCents(1.5,FrequencyRatioCalculator.equalTemperamentRatio(7)),1.9550008653874,1e-9)),
            new Case("ratio.invalid",()->{rejects(IllegalArgumentException.class,()->FrequencyRatioCalculator.ratio(0,440));rejects(IllegalArgumentException.class,()->FrequencyRatioCalculator.ratio(Double.MIN_VALUE,Double.MAX_VALUE));rejects(IllegalArgumentException.class,()->FrequencyRatioCalculator.cents(Double.NaN));}),
            new Case("harmonics.amplitudes",()->{var p=HarmonicSeriesModel.describe(220,4,2,48000);require(p.size()==4,"count");close(p.get(0).relativeAmplitude(),1,0);close(p.get(3).relativeAmplitude(),1./16,1e-15);close(p.get(2).frequencyHz(),660,0);}),
            new Case("harmonics.reject-aliasing",()->rejects(IllegalArgumentException.class,()->HarmonicSeriesModel.describe(8000,3,1,48000))),
            new Case("harmonics.invalid",()->{rejects(IllegalArgumentException.class,()->HarmonicSeriesModel.describe(440,0,1,48000));rejects(IllegalArgumentException.class,()->HarmonicSeriesModel.describe(440,3,-1,48000));}),
            new Case("envelope.known-decay",()->{var e=new ExponentialEnvelope(1,2);close(e.amplitudeAt(0),1,0);close(e.amplitudeAt(.5),1/Math.E,1e-15);}),
            new Case("envelope.zero-rate",()->close(new ExponentialEnvelope(0.5,0).amplitudeAt(100),.5,0)),
            new Case("envelope.estimate",()->close(ExponentialEnvelope.estimateLambda(1,Math.exp(-2),1),2,1e-14)),
            new Case("envelope.invalid",()->{rejects(IllegalArgumentException.class,()->new ExponentialEnvelope(1,-1));rejects(IllegalArgumentException.class,()->new ExponentialEnvelope(1,1).amplitudeAt(Double.NaN));rejects(IllegalArgumentException.class,()->ExponentialEnvelope.estimateLambda(1,2,1));}),
            new Case("consonance.exact-fifth",()->{var c=ConsonanceEvaluator.evaluate(1.5,16,10);require(c.numerator()==3&&c.denominator()==2,"3:2");close(c.signedErrorCents(),0,1e-12);}),
            new Case("consonance.bounds-grid",()->{for(int i=0;i<=1000;i++){var r=ConsonanceEvaluator.evaluate(1+i/1000.,16,10);require(r.score()>=0&&r.score()<=100,"score bounds");}}),
            new Case("consonance.invalid",()->{rejects(IllegalArgumentException.class,()->ConsonanceEvaluator.evaluate(2.1,16,10));rejects(IllegalArgumentException.class,()->ConsonanceEvaluator.evaluate(1.5,16,0));}),
            new Case("fft.impulse",()->{double[] r={1,0,0,0},i=new double[4];Radix2Fft.forward(r,i);for(int k=0;k<4;k++){close(r[k],1,1e-14);close(i[k],0,1e-14);}}),
            new Case("fft.complex-vs-direct-dft",()->{double[] r={1,.5,2,-1,0,4,.2,-.4},i={.1,2,0,1,3,0,-1,.3};double[] origR=r.clone(),origI=i.clone();Radix2Fft.forward(r,i);for(int k=0;k<r.length;k++){double er=0,ei=0;for(int j=0;j<r.length;j++){double a=-2*Math.PI*j*k/r.length;er+=origR[j]*Math.cos(a)-origI[j]*Math.sin(a);ei+=origR[j]*Math.sin(a)+origI[j]*Math.cos(a);}close(r[k],er,1e-12);close(i[k],ei,1e-12);}}),
            new Case("fft.invalid",()->{rejects(IllegalArgumentException.class,()->Radix2Fft.forward(new double[3],new double[3]));double[] a=new double[4];rejects(IllegalArgumentException.class,()->Radix2Fft.forward(a,a));rejects(IllegalArgumentException.class,()->Radix2Fft.forward(new double[]{Double.NaN,0},new double[2]));}),
            new Case("spectrum.silence",()->{var s=SpectralAnalyzer.analyze(new short[][]{new short[64]},48000,new ExperimentConfig(64,32,5,1024,42));require(s.peaks().isEmpty(),"silence has no peaks");close(s.totalNonDcPower(),0,0);}),
            new Case("spectrum.short-frame",()->{var s=SpectralAnalyzer.analyze(new short[][]{new short[12]},48000,new ExperimentConfig(64,32,5,1024,42));require(s.zeroPadded()&&s.windowsPerChannel()==1&&s.omittedTailFrames()==0,"short frames");}),
            new Case("spectrum.channels-validated",()->rejects(IllegalArgumentException.class,()->SpectralAnalyzer.analyze(new short[][]{new short[64],new short[32]},48000,new ExperimentConfig(64,32,5,1024,42)))),
            new Case("config.defaults",()->require(ConfigLoader.load(root().resolve("config/experiment.yml")).equals(ExperimentConfig.defaults()),"config defaults")),
            new Case("config.invalid",()->{rejects(IllegalArgumentException.class,()->new ExperimentConfig(100,50,5,1024,42));rejects(IllegalArgumentException.class,()->new ExperimentConfig(64,1,5,1024,42));Path p=Files.createTempFile("orama-invalid",".yml");try{Files.writeString(p,"fftSize: 64\nfftSize: 64\n");rejects(IllegalArgumentException.class,()->ConfigLoader.load(p));}finally{Files.delete(p);}}),
            new Case("wav.metadata",()->{var w=Pcm16Wav.read(fixture("Frappe"),ExperimentConfig.defaults().maxWavBytes());require(w.sampleRate()==48000&&w.channels().length==2&&w.frames()==1440000,"original fixture metadata");close(w.seconds(),30,0);}),
            new Case("wav.limit",()->rejects(IOException.class,()->Pcm16Wav.read(fixture("Frappe"),1024))),
            new Case("wav.truncated",()->{Path p=Files.createTempFile("orama-truncated",".wav");try{byte[] b;try(var in=Files.newInputStream(fixture("Frappe"))){b=in.readNBytes(44);}Files.write(p,b);rejects(IOException.class,()->Pcm16Wav.read(p,1024));}finally{Files.delete(p);}}),
            new Case("fixture.struck",()->{var r=report("Frappe");close(r.spectrum().binWidthHz(),48000./16384,0);require(r.fullScaleSampleCount()==0&&r.spectrum().windowsPerChannel()==174,"struck metadata");require(r.spectrum().peaks().get(0).bin()==494,"regression bin");close(r.peakDbfs(),-24.97966079038953,1e-8);}),
            new Case("fixture.continuous",()->{var r=report("Continu");close(r.durationSeconds(),40,0);require(r.fullScaleSampleCount()==0&&r.spectrum().windowsPerChannel()==233,"continuous metadata");require(r.spectrum().peaks().get(0).bin()==317,"regression bin");close(r.rmsDbfs(),-33.33124917933083,1e-8);}),
            new Case("fixture.determinism",()->require(report("Continu").toJson().equals(ExperimentRunner.analyze(fixture("Continu"),ExperimentConfig.defaults()).toJson()),"same data/config must reproduce exact report")),
            new Case("report.missing-osci",()->require(report("Frappe").toJson().contains("\"osci\":null"),"no invented coherence score"))
        );
        var all=new ArrayList<>(legacy);
        all.addAll(List.of(
            new Case("v2.config.defaults",()->require(AdvancedConfigLoader.load(root().resolve("config/advanced.yml")).equals(AdvancedConfig.defaults()),"advanced defaults")),
            new Case("v2.config.reject-invalid",()->{rejects(IllegalArgumentException.class,()->new AdvancedConfig(.1,-20,30,.8,6,-40,5));rejects(IllegalArgumentException.class,()->new AdvancedConfig(.1,-35,10,Double.NaN,6,-40,5));}),
            new Case("v2.refine.parabola",()->{double[] p=new double[30];for(int i=1;i<p.length;i++)p[i]=Math.exp(-Math.pow(i-12.25,2));var r=PeakRefiner.refine(p,2,4,-40,5).get(0);close(r.offsetBins(),.25,1e-12);close(r.estimatedHz(),24.5,1e-12);require(r.interpolated(),"interpolation");}),
            new Case("v2.refine.separation",()->{double[] p=new double[30];p[10]=1;p[13]=.8;p[20]=.4;var k=PeakRefiner.refine(p,1,5,-40,5);require(k.size()==2&&k.get(0).bin()==10&&k.get(1).bin()==20,"close candidate suppressed");}),
            new Case("v2.refine.threshold",()->{double[] p=new double[30];p[10]=1;p[25]=1e-6;require(PeakRefiner.refine(p,1,5,-40,5).size()==1,"relative threshold");}),
            new Case("v2.refine.silence",()->require(PeakRefiner.refine(new double[32],1,5,-40,5).isEmpty(),"no peak")),
            new Case("v2.refine.invalid",()->{double[] p=new double[32];p[5]=Double.NaN;rejects(IllegalArgumentException.class,()->PeakRefiner.refine(p,1,5,-40,5));rejects(IllegalArgumentException.class,()->PeakRefiner.refine(new double[32],1,5,-40,2));}),
            new Case("v2.detailed.defensive-copy",()->{var d=SpectralAnalyzer.detailed(new short[][]{new short[64]},48000,new ExperimentConfig(64,32,5,1024,42));var x=d.powerBins();x[1]=100;close(d.powerBins()[1],0,0);}),
            new Case("v2.temporal.rms",()->{short[][] p={{16384,-16384,16384,-16384,0,0,0,0,0}};var t=TemporalEnvelopeAnalyzer.analyze(p,4,1,-35,10,.85,3);require(t.frames().size()==3&&t.peakFrame()==0,"including partial tail");close(t.frames().get(0).rms(),.5,0);close(t.frames().get(2).endSeconds(),2.25,0);}),
            new Case("v2.temporal.silence",()->{var t=TemporalEnvelopeAnalyzer.analyze(new short[][]{new short[100]},100,.1,-35,10,.85,6);require(t.peakFrame()==-1&&t.decay().status().equals("SILENCE")&&t.frames().get(0).rmsDbfs()==null,"silence");}),
            new Case("v2.temporal.decay-known",()->{short[][] p={new short[200]};for(int b=0;b<20;b++)Arrays.fill(p[0],b*10,b*10+10,(short)Math.round(30000*Math.exp(-.2*b)));var t=TemporalEnvelopeAnalyzer.analyze(p,100,.1,-35,10,.85,6);require(t.decay().status().equals("ACCEPTED_LOCAL_FIT"),"known decay");close(t.decay().acceptedLambdaPerSecond(),2,.002);require(t.decay().rSquared()>.99999,"fit quality");}),
            new Case("v2.temporal.constant-rejected",()->{short[][] p={new short[200]};Arrays.fill(p[0],(short)1200);var t=TemporalEnvelopeAnalyzer.analyze(p,100,.1,-35,10,.85,6);require(t.decay().acceptedLambdaPerSecond()==null,"constant not decay");}),
            new Case("v2.temporal.too-short",()->{short[][] p={{1200,1000,700,400}};var t=TemporalEnvelopeAnalyzer.analyze(p,4,.25,-35,10,.85,6);require(t.decay().acceptedLambdaPerSecond()==null&&t.decay().status().equals("INSUFFICIENT_CONTIGUOUS_BLOCKS"),"short fit not accepted");}),
            new Case("v2.temporal.invalid",()->rejects(IllegalArgumentException.class,()->TemporalEnvelopeAnalyzer.analyze(new short[][]{new short[4],new short[2]},100,.1,-35,10,.85,6))),
            new Case("v2.resolution.silence",()->{var r=MultiResolutionAnalyzer.analyze(new short[][]{new short[512]},48000,new ExperimentConfig(128,64,5,1024,42),AdvancedConfig.defaults());require(r.scales().size()==3&&r.stability().status().equals("INSUFFICIENT_COMPARABLE_SCALES"),"silence");}),
            new Case("v2.relations.octave-fold",()->{var r=PeakRelations.describe(100,List.of(400.,150.),16,10);close(r.get(0).orderedRatio(),4,0);close(r.get(0).ratioWithinOctave(),2,0);require(r.get(0).removedOctaves()==1&&r.get(1).numerator()==3&&r.get(1).denominator()==2,"ratios");}),
            new Case("v2.relations.invalid",()->rejects(IllegalArgumentException.class,()->PeakRelations.describe(100,List.of(0.),16,10))),
            new Case("v2.fixture.base-regression",()->{var r=report("Frappe");require(r.spectrum().peaks().get(0).bin()==494&&r.advanced().spectral().primary().fftSize()==16384,"legacy base preserved");require(r.advanced().temporal().frames().size()==300,"100ms blocks");}),
            new Case("v2.fixture.continuous-resolution",()->{var r=report("Continu");var a=r.advanced();require(a.temporal().frames().size()==400&&a.spectral().scales().size()==3,"all scales and blocks");require(a.spectral().stability().comparableScales()==3,"all comparable");}),
            new Case("v2.report.schema",()->{String json=report("Frappe").toJson();require(json.contains("\"schemaVersion\":6")&&json.contains("\"advanced\":{")&&json.contains("\"osci\":null"),"additive versioned schema");})
        ));
        all.addAll(List.of(
            new Case("v3.config.defaults",()->require(PatternConfigLoader.load(root().resolve("config/pattern.yml")).equals(PatternConfig.defaults()),"pattern defaults")),
            new Case("v3.config.budget",()->rejects(IllegalArgumentException.class,()->new PatternConfig(12,31,2000,73,10000,10000))),
            new Case("v3.fibonacci.initial",()->{int[] expected={0,1,1,2,3,5,8,13,21,34};for(int i=0;i<expected.length;i++)require(FibonacciModel.value(i).equals(BigInteger.valueOf(expected[i])),"F("+i+")");}),
            new Case("v3.fibonacci.exact-large",()->require(FibonacciModel.value(100).equals(new BigInteger("354224848179261915075")),"exact BigInteger")),
            new Case("v3.fibonacci.recurrence",()->{for(int n=2;n<150;n++)require(FibonacciModel.value(n).equals(FibonacciModel.value(n-1).add(FibonacciModel.value(n-2))),"recurrence");}),
            new Case("v3.fibonacci.references",()->{var r=FibonacciModel.referenceRatios(12);require(r.size()==11,"reference count");close(r.get(0),2,0);close(r.get(1),1.5,0);require(Math.abs(r.get(10)-GoldenRatioModel.PHI)<.0001,"convergence");}),
            new Case("v3.fibonacci.invalid",()->{rejects(IllegalArgumentException.class,()->FibonacciModel.value(-1));rejects(IllegalArgumentException.class,()->FibonacciModel.value(4097));rejects(IllegalArgumentException.class,()->FibonacciModel.referenceRatios(1));}),
            new Case("v3.phi.identity",()->close(GoldenRatioModel.PHI*GoldenRatioModel.PHI,GoldenRatioModel.PHI+1,1e-14)),
            new Case("v3.phi.section",()->close(GoldenRatioModel.sectionFraction(),GoldenRatioModel.PHI-1,1e-14)),
            new Case("v3.phi.distance",()->{close(GoldenRatioModel.signedDistanceCents(GoldenRatioModel.PHI,GoldenRatioModel.PHI),0,0);close(GoldenRatioModel.signedDistanceCents(2,1),1200,1e-12);}),
            new Case("v3.primes.known",()->require(PrimeModel.primesUpTo(31).equals(List.of(2,3,5,7,11,13,17,19,23,29,31)),"primes")),
            new Case("v3.primes.count",()->require(PrimeModel.primesUpTo(10000).size()==1229,"pi(10000)")),
            new Case("v3.primes.primality",()->{require(!PrimeModel.isPrime(1)&&!PrimeModel.isPrime(-5)&&!PrimeModel.isPrime(49)&&PrimeModel.isPrime(2)&&PrimeModel.isPrime(2147483647),"primality");}),
            new Case("v3.primes.ratios",()->{var r=PrimeModel.referenceRatios(5);require(r.equals(List.of(1.5,5./3)),"prime ratios in octave");}),
            new Case("v3.primes.invalid",()->rejects(IllegalArgumentException.class,()->PrimeModel.referenceRatios(1000))),
            new Case("v3.zeta.zeta2",()->{var z=ZetaRealModel.estimate(2,10000);double known=Math.PI*Math.PI/6;require(known>=z.partialSum()+z.tailLower()-1e-14&&known<=z.partialSum()+z.tailUpper()+1e-14,"tail bound");}),
            new Case("v3.zeta.zeta4",()->{var z=ZetaRealModel.estimate(4,100);double known=Math.pow(Math.PI,4)/90;require(known>=z.partialSum()+z.tailLower()-1e-14&&known<=z.partialSum()+z.tailUpper()+1e-14,"tail bound");}),
            new Case("v3.zeta.invalid",()->{rejects(IllegalArgumentException.class,()->ZetaRealModel.estimate(1,100));rejects(IllegalArgumentException.class,()->ZetaRealModel.estimate(2,0));}),
            new Case("v3.symmetry.mirror",()->{close(SymmetryAnalyzer.mirrorScore(new double[]{1,2,3,2,1}).orElseThrow(),1,0);close(SymmetryAnalyzer.mirrorScore(new double[]{1,0}).orElseThrow(),0,0);}),
            new Case("v3.symmetry.scale",()->close(SymmetryAnalyzer.mirrorScore(new double[]{1,4,2,3}).orElseThrow(),SymmetryAnalyzer.mirrorScore(new double[]{10,40,20,30}).orElseThrow(),1e-15)),
            new Case("v3.symmetry.no-energy",()->{require(SymmetryAnalyzer.mirrorScore(new double[]{0,0,0}).isEmpty(),"silence");require(SymmetryAnalyzer.mirrorScore(new double[]{0,1,0}).isEmpty(),"no paired energy");}),
            new Case("v3.symmetry.invalid",()->rejects(IllegalArgumentException.class,()->SymmetryAnalyzer.mirrorScore(new double[]{1,-1}))),
            new Case("v3.symmetry.constant",()->{var r=SymmetryControlAnalyzer.analyze(new double[]{2,2,2,2},PatternConfig.defaults());require(r.status().equals("NO_CONTRAST")&&r.controls()==null,"constant no control inference");}),
            new Case("v3.symmetry.controls",()->{double[] v={1,2,3,4,4,3,2,1};var a=SymmetryControlAnalyzer.analyze(v,PatternConfig.defaults());require(a.equals(SymmetryControlAnalyzer.analyze(v,PatternConfig.defaults()))&&a.controls().validTrials()==999,"deterministic");close(a.score(),1,0);require(a.controls().tailFraction()<.2,"exact mirror unusual among shuffles");}),
            new Case("v3.symmetry.budget",()->{var r=SymmetryControlAnalyzer.analyze(new double[201],new PatternConfig(12,31,100,1,200,100));require(r.status().equals("BLOCK_BUDGET_EXCEEDED")&&r.controls()==null,"explicit skip");}),
            new Case("v3.ratio.exact-phi",()->{var r=RatioControlAnalyzer.analyze(List.of(GoldenRatioModel.PHI,GoldenRatioModel.PHI),PatternConfig.defaults());close(r.studies().get(0).meanErrorCents(),0,0);require(r.studies().get(0).controls().validTrials()==999,"control count");}),
            new Case("v3.ratio.phi-target-control",()->{var r=RatioControlAnalyzer.analyze(List.of(GoldenRatioModel.PHI,GoldenRatioModel.PHI,GoldenRatioModel.PHI),PatternConfig.defaults());require(r.studies().get(0).controls().tailFraction()==.001,"descriptive tail");}),
            new Case("v3.ratio.deterministic",()->{var input=List.of(1.2,1.5,1.8);var a=RatioControlAnalyzer.analyze(input,PatternConfig.defaults());require(a.equals(RatioControlAnalyzer.analyze(input,PatternConfig.defaults())),"repeat");}),
            new Case("v3.ratio.insufficient",()->{var a=RatioControlAnalyzer.analyze(List.of(1.5),PatternConfig.defaults());require(a.status().equals("INSUFFICIENT_RATIOS")&&a.studies().stream().allMatch(s->s.controls()==null),"no one-observation controls");}),
            new Case("v3.ratio.invalid",()->rejects(IllegalArgumentException.class,()->RatioControlAnalyzer.analyze(List.of(2.1),PatternConfig.defaults()))),
            new Case("v3.fixture.pattern",()->{var r=report("Frappe");require(r.pattern().ratios().observations()==4&&r.pattern().symmetry().blocks()==300,"acoustic data attached");require(r.pattern().ratios().studies().size()==3,"all families");}),
            new Case("v3.report.schema",()->{String json=report("Continu").toJson();require(json.contains("\"schemaVersion\":6")&&json.contains("\"pattern\":{")&&json.contains("\"osci\":null"),"additive report");})
        ));
        all.addAll(List.of(
            new Case("v4.config.defaults",()->require(PerceptionInfoConfigLoader.load(root().resolve("config/perception-info.yml")).equals(PerceptionInfoConfig.defaults()),"perception defaults")),
            new Case("v4.config.invalid",()->rejects(IllegalArgumentException.class,()->new PerceptionInfoConfig(50,2000,16,20,20,-20,-40,-6,199,97,10000))),
            new Case("v4.partial.invalid-power",()->rejects(IllegalArgumentException.class,()->new SpectralPartial(220,1.01))),
            new Case("v4.harmonicity.grid",()->{var r=HarmonicityAnalyzer.analyze(List.of(new SpectralPartial(220,.45),new SpectralPartial(440,.3),new SpectralPartial(660,.1)),1,PerceptionInfoConfig.defaults());require(r.matchedCount()==3,"all partials");close(r.gridHz(),220,1e-10);close(r.fractionOfCandidatePowerMatched(),1,1e-12);close(r.fractionOfTotalPowerMatched(),.85,1e-12);}),
            new Case("v4.harmonicity.insufficient",()->require(HarmonicityAnalyzer.analyze(List.of(new SpectralPartial(220,.9)),1,PerceptionInfoConfig.defaults()).gridHz()==null,"single peak no grid")),
            new Case("v4.harmonicity.no-grid",()->{var c=new PerceptionInfoConfig(200,220,4,10,20,-40,-20,-6,199,97,10000);var r=HarmonicityAnalyzer.analyze(List.of(new SpectralPartial(220,.5),new SpectralPartial(331,.4)),.1,c);require(r.status().equals("NO_MULTI_PARTIAL_GRID"),"restricted grid");}),
            new Case("v4.harmonicity.overlap-invalid",()->rejects(IllegalArgumentException.class,()->HarmonicityAnalyzer.analyze(List.of(new SpectralPartial(220,.7),new SpectralPartial(440,.7)),1,PerceptionInfoConfig.defaults()))),
            new Case("v4.harmonicity.secondary-coverage",()->{var c=new PerceptionInfoConfig(210,230,4,10,20,-40,-20,-6,199,97,10000);var r=HarmonicityAnalyzer.analyze(List.of(new SpectralPartial(220,.8),new SpectralPartial(440,.01),new SpectralPartial(333,.1)),.1,c);close(r.fractionOfOtherCandidatePowerMatched(),1./11,1e-12);}),
            new Case("v4.roughness.unison",()->close(RoughnessAnalyzer.kernel(440,440),0,0)),
            new Case("v4.roughness.maximum",()->{double x=Math.log(5.75/3.5)/(5.75-3.5);double f=440;double d=x*(.0207*f+18.96)/.24;close(RoughnessAnalyzer.kernel(f,f+d),1,1e-12);}),
            new Case("v4.roughness.symmetry",()->close(RoughnessAnalyzer.kernel(440,465),RoughnessAnalyzer.kernel(465,440),0)),
            new Case("v4.roughness.far",()->require(RoughnessAnalyzer.kernel(440,880)<RoughnessAnalyzer.kernel(440,465),"kernel decreases for distant pair")),
            new Case("v4.roughness.bounds",()->{var r=RoughnessAnalyzer.analyze(List.of(new SpectralPartial(100,.3),new SpectralPartial(120,.2),new SpectralPartial(500,.1)));require(r.pairCount()==3&&r.normalizedWeightedKernel()>=0&&r.normalizedWeightedKernel()<=1,"bounded pair proxy");}),
            new Case("v4.roughness.insufficient",()->require(RoughnessAnalyzer.analyze(List.of()).normalizedWeightedKernel()==null,"empty")),
            new Case("v4.beating.candidates",()->{var p=BeatingAnalyzer.analyze(List.of(new SpectralPartial(440,.2),new SpectralPartial(450,.2),new SpectralPartial(700,.2)),20,2);require(p.size()==1,"only close pair");close(p.get(0).differenceHz(),10,0);close(p.get(0).amplitudeContrastProxy(),1,1e-12);}),
            new Case("v4.beating.resolution",()->require(BeatingAnalyzer.analyze(List.of(new SpectralPartial(440,.2),new SpectralPartial(441,.2)),20,2).isEmpty(),"unresolved pair")),
            new Case("v4.balance.centroid",()->{var b=SpectralBalanceAnalyzer.analyze(List.of(new SpectralPartial(100,.25),new SpectralPartial(300,.25)));close(b.centroidHz(),200,0);close(b.spreadHz(),100,0);close(b.coverage(),.5,0);}),
            new Case("v4.entropy.uniform",()->{var r=ShannonEntropy.ofCounts(new long[]{10,10,10,10});close(r.bits(),2,1e-12);close(r.normalized(),1,1e-12);}),
            new Case("v4.entropy.constant",()->close(ShannonEntropy.ofCounts(new long[]{0,12,0,0}).bits(),0,0)),
            new Case("v4.entropy.known",()->close(ShannonEntropy.ofCounts(new long[]{1,1,0,0}).bits(),1,1e-12)),
            new Case("v4.entropy.empty",()->require(ShannonEntropy.ofCounts(new long[4]).bits()==null,"empty entropy")),
            new Case("v4.entropy.invalid",()->rejects(IllegalArgumentException.class,()->ShannonEntropy.ofCounts(new long[]{1,-1}))),
            new Case("v4.graph.directed",()->{var g=TransitionGraph.analyze(new int[]{0,1,2,2},4);require(g.directedEdges()==3&&g.selfLoops()==1&&g.visitedStates()==3&&g.stronglyConnectedComponents()==3,"graph");close(g.reachableOrderedFraction(),.5,1e-12);}),
            new Case("v4.graph.cycle",()->{var g=TransitionGraph.analyze(new int[]{0,1,2,0},4);require(g.stronglyConnectedComponents()==1,"cycle");close(g.reachableOrderedFraction(),1,0);}),
            new Case("v4.graph.defensive",()->{var g=TransitionGraph.analyze(new int[]{0,1},4);g.transitions()[0][1]=100;require(g.transitions()[0][1]==1,"defensive copy");}),
            new Case("v4.markov.alternating",()->{var m=MarkovChainEstimator.estimate(TransitionGraph.analyze(new int[]{0,1,0,1,0},4));close(m.probabilities()[0][1],1,0);close(m.conditionalEntropyBits(),0,0);close(m.selfTransitionFraction(),0,0);require(m.probabilities()[2][0]==null,"unknown row");}),
            new Case("v4.markov.row-weights",()->{var m=MarkovChainEstimator.estimate(TransitionGraph.analyze(new int[]{0,0,1,0},4));close(m.probabilities()[0][0],.5,0);close(m.conditionalEntropyBits(),2./3,1e-12);close(m.selfTransitionFraction(),1./3,1e-12);}),
            new Case("v4.markov.no-transition",()->{var m=MarkovChainEstimator.estimate(TransitionGraph.analyze(new int[]{1},4));require(m.conditionalEntropyBits()==null&&m.probabilities()[1][1]==null,"no invented row");}),
            new Case("v4.info.states",()->{var c=PerceptionInfoConfig.defaults();require(InformationAnalyzer.state(0,1,c)==0&&InformationAnalyzer.state(.005,1,c)==0&&InformationAnalyzer.state(.05,1,c)==1&&InformationAnalyzer.state(.2,1,c)==2&&InformationAnalyzer.state(1,1,c)==3,"level quantization");}),
            new Case("v4.info.silence",()->require(InformationAnalyzer.analyze(new double[8],PerceptionInfoConfig.defaults()).status().equals("SILENCE"),"silence")),
            new Case("v4.info.constant",()->{var r=InformationAnalyzer.analyze(new double[]{1,1,1,1},PerceptionInfoConfig.defaults());require(r.status().equals("CONSTANT_STATE")&&r.controls()==null,"constant no control");}),
            new Case("v4.info.order-control",()->{double[] v=new double[100];for(int i=0;i<v.length;i++)v[i]=i%2==0?.02:1;var a=InformationAnalyzer.analyze(v,PerceptionInfoConfig.defaults());close(a.marginal().bits(),1,1e-12);close(a.markov().conditionalEntropyBits(),0,1e-12);require(a.controls().meanConditionalBits()>.8&&a.controls().lowerTailFraction()<=.01,"permutation reveals order");}),
            new Case("v4.info.determinism",()->{double[] v={.01,.5,.1,1,.5,1,.01,.1};var a=InformationAnalyzer.analyze(v,PerceptionInfoConfig.defaults());var b=InformationAnalyzer.analyze(v,PerceptionInfoConfig.defaults());require(a.controls().equals(b.controls())&&Arrays.equals(a.states(),b.states()),"seeded control");}),
            new Case("v4.fixture.perception-info",()->{var p=report("Continu").perceptionInfo();require(p.harmonicity().partialCount()==5&&p.information().blocks()==400&&p.information().graph().transitionCount()==399,"reference features");}),
            new Case("v4.schema",()->{String json=report("Frappe").toJson();require(json.contains("\"schemaVersion\":6")&&json.contains("\"perceptionInfo\":{")&&json.contains("\"osci\":null"),"additive report");})
        ));
        all.addAll(List.of(
            new Case("v5.config.defaults",()->require(DynamicsConfigLoader.load(root().resolve("config/dynamics.yml")).equals(DynamicsConfig.defaults()),"dynamics defaults")),
            new Case("v5.config.invalid",()->rejects(IllegalArgumentException.class,()->new DynamicsConfig(16,3,1e-12,3,1,2,.1,2000,199,113,1000,10000,8191,4096,-40,4000))),
            new Case("v5.higuchi.linear",()->{double[] v=new double[100];for(int i=0;i<v.length;i++)v[i]=i;var h=HiguchiFractalAnalyzer.analyze(v,16);close(h.dimensionEstimate(),1,1e-12);close(h.rSquared(),1,1e-12);}),
            new Case("v5.higuchi.scale-invariance",()->{double[] v={1,4,2,7,3,4,6,2,5,8,2,4,7,1,4,2,5,3,2,1};double[] w=Arrays.stream(v).map(x->2*x).toArray();close(HiguchiFractalAnalyzer.analyze(v,4).dimensionEstimate(),HiguchiFractalAnalyzer.analyze(w,4).dimensionEstimate(),1e-12);}),
            new Case("v5.higuchi.constant",()->{double[] v=new double[20];Arrays.fill(v,1);require(HiguchiFractalAnalyzer.analyze(v,8).dimensionEstimate()==null,"constant no fit");}),
            new Case("v5.higuchi.short",()->require(HiguchiFractalAnalyzer.analyze(new double[8],5).status().equals("INSUFFICIENT_SAMPLES"),"short no fit")),
            new Case("v5.higuchi.invalid",()->rejects(IllegalArgumentException.class,()->HiguchiFractalAnalyzer.analyze(new double[]{Double.NaN},5))),
            new Case("v5.ordinal.monotone",()->{var r=OrdinalPatternAnalyzer.analyze(new double[]{1,2,3,4,5},3,0);close(r.bits(),0,0);require(r.validWindows()==3,"all valid");}),
            new Case("v5.ordinal.alternating",()->{var r=OrdinalPatternAnalyzer.analyze(new double[]{0,1,0,1,0,1},2,0);close(r.bits(),-(3./5*Math.log(3./5)+2./5*Math.log(2./5))/Math.log(2),1e-12);}),
            new Case("v5.ordinal.ties",()->{var r=OrdinalPatternAnalyzer.analyze(new double[]{1,1,2,3},3,0);require(r.tiedWindows()==1&&r.validWindows()==1,"tie exclusion");}),
            new Case("v5.ordinal.all-tied",()->require(OrdinalPatternAnalyzer.analyze(new double[]{1,1,1,1},3,0).normalized()==null,"no made up zero")),
            new Case("v5.ordinal.bounds",()->{var r=OrdinalPatternAnalyzer.analyze(new double[]{3,1,4,2,8,7,5,9,6},3,0);require(r.normalized()>=0&&r.normalized()<=1,"entropy bounds");}),
            new Case("v5.recurrence.periodic",()->{var r=RecurrenceAnalyzer.analyze(new double[]{0,1,0,1,0,1},2,1,0,.01);require(r.vectors()==5&&r.eligiblePairs()==10&&r.recurrentPairs()==4&&r.diagonalLinePoints()==3,"enumerated recurrent pairs");close(r.recurrenceRate(),.4,1e-12);close(r.diagonalFraction(),.75,1e-12);}),
            new Case("v5.recurrence.constant",()->require(RecurrenceAnalyzer.analyze(new double[]{1,1,1,1,1},2,1,0,.1).status().equals("CONSTANT_SERIES"),"constant")),
            new Case("v5.recurrence.theiler",()->{var r=RecurrenceAnalyzer.analyze(new double[]{0,1,0,1,0,1},2,1,2,.01);require(r.eligiblePairs()==3&&r.recurrentPairs()==1,"exclusion");}),
            new Case("v5.recurrence.no-pairs",()->{var r=RecurrenceAnalyzer.analyze(new double[]{0,1,3,7,9},2,1,0,.001);require(r.recurrentPairs()==0&&r.diagonalFraction()==null,"empty recurrent set");}),
            new Case("v5.logistic.stable",()->{var r=LogisticMapStudy.estimate(2.8,.1234567,1000,10000);close(r.lyapunovEstimate(),Math.log(.8),1e-10);}),
            new Case("v5.logistic.chaotic-reference",()->{var r=LogisticMapStudy.estimate(4,.1234567,1000,10000);close(r.lyapunovEstimate(),Math.log(2),.01);}),
            new Case("v5.logistic.zero-derivative",()->require(LogisticMapStudy.estimate(4,.5,0,10).lyapunovEstimate()==null,"zero derivative no finite value")),
            new Case("v5.logistic.invalid",()->rejects(IllegalArgumentException.class,()->LogisticMapStudy.estimate(4.1,.2,0,10))),
            new Case("v5.dynamics.reproducible",()->{double[] v={1,5,2,4,8,4,3,1,8,2,4,6,9,2,4,5,6,7,3,2};var a=DynamicsStudy.analyze(v,DynamicsConfig.defaults());var b=DynamicsStudy.analyze(v,DynamicsConfig.defaults());require(a.equals(b),"deterministic controls");}),
            new Case("v5.dynamics.budget",()->require(DynamicsStudy.analyze(new double[2001],DynamicsConfig.defaults()).status().equals("BLOCK_BUDGET_EXCEEDED"),"explicit skip")),
            new Case("v5.frame.centroid",()->{var r=SpectralFrameFeatures.analyze(new double[]{99,1,0,1},100);close(r.totalPower(),2,0);close(r.centroidHz(),200,0);close(r.spreadHz(),100,0);require(r.dominantBin()==1,"tie lower bin");close(r.entropyNormalized(),Math.log(2)/Math.log(3),1e-12);}),
            new Case("v5.frame.silence",()->require(SpectralFrameFeatures.analyze(new double[]{0,0,0},10).centroidHz()==null,"no spectral metrics")),
            new Case("v5.frame.flux",()->{close(SpectralFrameFeatures.flux(new double[]{0,1,0},new double[]{0,1,0}),0,0);close(SpectralFrameFeatures.flux(new double[]{0,1,0},new double[]{0,0,1}),1,0);}),
            new Case("v5.frame.flux-invalid",()->rejects(IllegalArgumentException.class,()->SpectralFrameFeatures.flux(new double[]{0,0},new double[]{0,1}))),
            new Case("v5.stft.silence",()->{var r=TimeSpectralAnalyzer.analyze(new short[][]{new short[8192]},48000,DynamicsConfig.defaults());require(r.activeFrames()==0&&r.frames().size()==1&&r.meanFlux()==null,"no active frame");}),
            new Case("v5.stft.short",()->require(TimeSpectralAnalyzer.analyze(new short[][]{new short[100]},48000,DynamicsConfig.defaults()).status().equals("NO_FULL_WINDOW"),"no padding")),
            new Case("v5.stft.invalid",()->rejects(IllegalArgumentException.class,()->TimeSpectralAnalyzer.analyze(new short[][]{new short[2],new short[3]},48000,DynamicsConfig.defaults()))),
            new Case("v5.fixture.dynamics",()->{var r=report("Continu").dynamics();require(r.dynamics().blocks()==400&&r.stft().totalFrames()==467&&r.stft().activeFrames()>0,"recording descriptors");}),
            new Case("v5.schema",()->{String json=report("Frappe").toJson();require(json.contains("\"schemaVersion\":6")&&json.contains("\"dynamics\":{")&&json.contains("\"osci\":null"),"additive report");})
        ));
        all.addAll(List.of(
            new Case("v6.profile.defaults",()->require(HybridConfigLoader.load(root().resolve("config/hybrid.yml")).equals(Profile.defaults()),"same CLI/API policy")),
            new Case("v6.profile.invalid-weight",()->{for(double w:new double[]{0,1,-1,Double.NaN,Double.POSITIVE_INFINITY})rejects(IllegalArgumentException.class,()->new Profile(w,.8,.01));}),
            new Case("v6.profile.invalid-gates",()->{rejects(IllegalArgumentException.class,()->new Profile(.5,0,.01));rejects(IllegalArgumentException.class,()->new Profile(.5,.8,0));rejects(IllegalArgumentException.class,()->new Profile(.5,.8,1.1));}),
            new Case("v6.input.invalid",()->{rejects(IllegalArgumentException.class,()->new Input(.8,.9,false,.2,.3));rejects(IllegalArgumentException.class,()->new Input(.9,.2,false,Double.NaN,.3));rejects(IllegalArgumentException.class,()->new Input(.9,.2,false,.2,-.1));rejects(IllegalArgumentException.class,()->new Input(.9,0,false,.2,.3));}),
            new Case("v6.score.hand-calculated",()->{var r=HybridEvaluator.evaluate(new Input(.9,.2,false,.6,.2),Profile.defaults());close(r.experimentalComposite(),70,1e-12);close(r.harmonicity().weightedPoints(),30,1e-12);close(r.smoothness().weightedPoints(),40,1e-12);close(r.availableWeight(),1,0);}),
            new Case("v6.score.unequal-weights",()->{var r=HybridEvaluator.evaluate(new Input(.9,.2,false,.6,.2),new Profile(.75,.8,.01));close(r.experimentalComposite(),65,1e-12);}),
            new Case("v6.score.extremes",()->{close(HybridEvaluator.evaluate(new Input(1,.2,false,1.,0.),Profile.defaults()).experimentalComposite(),100,0);close(HybridEvaluator.evaluate(new Input(1,.2,false,0.,1.),Profile.defaults()).experimentalComposite(),0,0);}),
            new Case("v6.score.ablation",()->{var r=HybridEvaluator.evaluate(new Input(.9,.2,false,.6,.2),Profile.defaults());close(r.withoutHarmonicity(),80,1e-12);close(r.withoutSmoothness(),60,1e-12);close(r.minimumAcrossWeights(),60,1e-12);close(r.maximumAcrossWeights(),80,1e-12);}),
            new Case("v6.score.low-coverage",()->{var r=HybridEvaluator.evaluate(new Input(.79,.2,false,.6,.2),Profile.defaults());require(r.experimentalComposite()==null&&r.harmonicity().status()==Status.LOW_CANDIDATE_COVERAGE&&r.availableWeight()==0,"withhold composite");}),
            new Case("v6.score.low-secondary",()->{var r=HybridEvaluator.evaluate(new Input(.95,.009,false,.9,.1),Profile.defaults());require(r.experimentalComposite()==null&&r.smoothness().status()==Status.LOW_SECONDARY_POWER&&r.harmonicity().raw()==.9,"raw retained");}),
            new Case("v6.score.boundary",()->require(HybridEvaluator.evaluate(new Input(.8,.01,false,.6,.2),Profile.defaults()).experimentalComposite()!=null,"inclusive coverage boundaries")),
            new Case("v6.score.missing",()->{var r=HybridEvaluator.evaluate(new Input(.9,.2,false,null,.2),Profile.defaults());require(r.experimentalComposite()==null&&r.harmonicity().status()==Status.MISSING_FEATURE&&r.withoutHarmonicity()==null,"no reweighting on missing");close(r.availableWeight(),.5,0);}),
            new Case("v6.score.silence",()->{var r=HybridEvaluator.evaluate(new Input(0,0,false,null,null),Profile.defaults());require(r.experimentalComposite()==null&&r.availableWeight()==0,"silence is not a zero score");}),
            new Case("v6.score.padded",()->{var r=HybridEvaluator.evaluate(new Input(.9,.2,true,.6,.2),Profile.defaults());require(r.experimentalComposite()==null&&r.harmonicity().status()==Status.NO_FULL_WINDOW,"no padded score");}),
            new Case("v6.compare.dominance",()->{var p=Profile.defaults();var a=HybridEvaluator.evaluate(new Input(.9,.2,false,.8,.2),p);var b=HybridEvaluator.evaluate(new Input(.9,.2,false,.5,.3),p);require(HybridEvaluator.compare(a,b).ordering()==Ordering.A_DOMINATES&&HybridEvaluator.compare(b,a).ordering()==Ordering.B_DOMINATES,"dominance in both directions");}),
            new Case("v6.compare.crossing",()->{var p=Profile.defaults();var a=HybridEvaluator.evaluate(new Input(.9,.2,false,.8,.6),p);var b=HybridEvaluator.evaluate(new Input(.9,.2,false,.5,.4),p);var c=HybridEvaluator.compare(a,b);require(c.ordering()==Ordering.WEIGHT_DEPENDENT,"tradeoff");close(c.harmonicityWeightAtTie(),.4,1e-12);close(c.differenceAtProfile(),5,1e-12);}),
            new Case("v6.compare.identical",()->{var a=HybridEvaluator.evaluate(new Input(.9,.2,false,.4,.5),Profile.defaults());require(HybridEvaluator.compare(a,a).ordering()==Ordering.IDENTICAL,"tie");}),
            new Case("v6.compare.incomplete",()->{var p=Profile.defaults();var a=HybridEvaluator.evaluate(new Input(.9,.2,false,.4,.5),p);var b=HybridEvaluator.evaluate(new Input(.9,.002,false,.4,.5),p);require(HybridEvaluator.compare(a,b).ordering()==Ordering.NOT_COMPARABLE,"missing evidence");}),
            new Case("v6.compare.profile-mismatch",()->{var i=new Input(.9,.2,false,.4,.5);require(HybridEvaluator.compare(HybridEvaluator.evaluate(i,Profile.defaults()),HybridEvaluator.evaluate(i,new Profile(.7,.8,.01))).ordering()==Ordering.NOT_COMPARABLE,"same policy required");}),
            new Case("v6.fixture.frapped",()->{var a=report("Frappe").hybrid().result();require(a.harmonicity().status()==Status.AVAILABLE,"eligible");close(a.experimentalComposite(),100*(a.input().harmonicityOutsideDominant()+1-a.input().roughness())/2,1e-12);}),
            new Case("v6.fixture.continu",()->{var a=report("Continu").hybrid().result();require(a.input().secondaryPower()<.01&&a.experimentalComposite()==null&&a.harmonicity().status()==Status.LOW_SECONDARY_POWER,"weak secondary evidence");}),
            new Case("v6.fixture.sensitivity",()->{var p=HybridConfigLoader.load(root().resolve("config/hybrid-sensitivity.yml"));var a=HybridEvaluator.evaluate(report("Continu").hybrid().result().input(),p);require(a.experimentalComposite()!=null,"relaxed guard produces research-only value");}),
            new Case("v6.report.schema",()->{var json=report("Frappe").toJson();require(json.contains("\"hybrid\":{")&&json.contains("\"osci\":null")&&json.contains("UNVALIDATED_NO_LISTENING_CALIBRATION"),"separate composite from OSCI");}),
            new Case("v6.config.strict",()->{Path p=Files.createTempFile("hybrid-config",".yml");try{for(String y:List.of("harmonicityWeight: .5\n","harmonicityWeight: .5\nharmonicityWeight: .6\n","unknown: .5\n","harmonicityWeight: NaN\nminimumCandidateCoverage: .8\nminimumSecondaryPower: .01")){Files.writeString(p,y);rejects(IllegalArgumentException.class,()->HybridConfigLoader.load(p));}}finally{Files.delete(p);}})
        ));
        return List.copyOf(all);
    }
    public static void main(String[] args)throws Exception{
        int pass=0,fail=0;
        for(var c:cases()){try{c.check().run();pass++;System.out.println("PASS "+c.name());}catch(Throwable e){fail++;System.err.println("FAIL "+c.name()+": "+e);e.printStackTrace(System.err);}}
        System.out.printf("RESULT pass=%d fail=%d total=%d%n",pass,fail,pass+fail);
        if(fail>0)System.exit(1);
    }
}
