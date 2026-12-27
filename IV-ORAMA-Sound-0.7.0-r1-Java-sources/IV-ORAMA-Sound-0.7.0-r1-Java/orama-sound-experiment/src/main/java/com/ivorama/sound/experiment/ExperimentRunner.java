package com.ivorama.sound.experiment;
import com.ivorama.sound.core.*;
import com.ivorama.sound.evaluation.HybridEvaluator.Profile;
import com.ivorama.sound.acoustics.TemporalEnvelopeAnalyzer;
import com.ivorama.sound.harmony.PeakRelations;
import java.util.List;
import com.ivorama.sound.spectral.MultiResolutionAnalyzer;
import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.*;


public final class ExperimentRunner {
    private ExperimentRunner(){}
    public static ExperimentReport analyze(Path wav,ExperimentConfig cfg)throws IOException{
        return analyze(wav,cfg,AdvancedConfig.defaults());
    }
    public static ExperimentReport analyze(Path wav,ExperimentConfig cfg,AdvancedConfig ac)throws IOException{
        return analyze(wav,cfg,ac,PatternConfig.defaults());
    }
    public static ExperimentReport analyze(Path wav,ExperimentConfig cfg,AdvancedConfig ac,PatternConfig pc)throws IOException{
        return analyze(wav,cfg,ac,pc,PerceptionInfoConfig.defaults());
    }
    public static ExperimentReport analyze(Path wav,ExperimentConfig cfg,AdvancedConfig ac,PatternConfig pc,PerceptionInfoConfig ic)throws IOException{
        return analyze(wav,cfg,ac,pc,ic,DynamicsConfig.defaults());
    }
    public static ExperimentReport analyze(Path wav,ExperimentConfig cfg,AdvancedConfig ac,PatternConfig pc,PerceptionInfoConfig ic,DynamicsConfig dc)throws IOException{
        return analyze(wav,cfg,ac,pc,ic,dc,Profile.defaults());
    }
    public static ExperimentReport analyze(Path wav,ExperimentConfig cfg,AdvancedConfig ac,PatternConfig pc,PerceptionInfoConfig ic,DynamicsConfig dc,Profile profile)throws IOException{
        String digestBefore=hash(wav,cfg.maxWavBytes());
        var recording=Pcm16Wav.read(wav,cfg.maxWavBytes());
        String digestAfter=hash(wav,cfg.maxWavBytes());
        if(!digestBefore.equals(digestAfter)) throw new IOException("file changed during read");
        double squares=0,peak=0;long fullScale=0,count=0;
        for(short[] c:recording.channels()) for(short s:c){
            double v=s/32768.0;peak=Math.max(peak,Math.abs(v));squares+=v*v;count++;
            if(s==Short.MIN_VALUE||s==Short.MAX_VALUE)fullScale++;
        }
        var temporal=TemporalEnvelopeAnalyzer.analyze(recording.channels(),recording.sampleRate(),ac.rmsBlockSeconds(),ac.decayFloorDb(),ac.minimumDeclineDb(),ac.minimumRSquared(),ac.minimumPoints());
        var multi=MultiResolutionAnalyzer.analyze(recording.channels(),recording.sampleRate(),cfg,ac);
        var candidates=multi.primary().candidates();
        var relations=candidates.isEmpty()?List.<PeakRelations.Relation>of():PeakRelations.describe(candidates.get(0).estimatedHz(),candidates.stream().skip(1).map(p->p.estimatedHz()).collect(java.util.stream.Collectors.toList()),16,10);
        var info=PerceptionInfoReport.analyze(ic,multi,temporal,recording.frames());
        return new ExperimentReport(wav.getFileName().toString(),digestBefore,recording.sampleRate(),
            recording.channels().length,recording.frames(),recording.seconds(),db(peak),db(StrictMath.sqrt(squares/count)),
            fullScale,cfg,multi.base(),new AdvancedReport(ac,temporal,multi,relations),PatternReport.analyze(pc,relations,temporal,recording.frames()),info,DynamicsReport.analyze(dc,temporal,recording.frames(),recording.channels(),recording.sampleRate()),HybridReport.analyze(profile,multi,info));
    }
    private static Double db(double value){return value==0?null:20*StrictMath.log10(value);}
    private static String hash(Path file,long limit)throws IOException{
        try{
            var digest=MessageDigest.getInstance("SHA-256");
            try(var in=Files.newInputStream(file)){byte[] b=new byte[8192];long count=0;int n;while((n=in.read(b))!=-1){count+=n;if(count>limit)throw new IOException("file exceeds configured limit");digest.update(b,0,n);}}
            byte[] bytes=digest.digest();
            var out=new StringBuilder(bytes.length*2);
            for(byte b:bytes){int v=b&255;out.append(Character.forDigit(v>>>4,16)).append(Character.forDigit(v&15,16));}
            return out.toString();
        }catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
    public static void main(String[] args)throws IOException{
        if(args.length<3||args.length>8)throw new IllegalArgumentException("Usage: ExperimentRunner config.yml input.wav output.json [advanced.yml] [pattern.yml] [perception-info.yml] [dynamics.yml] [hybrid.yml]");
        var cfg=ConfigLoader.load(Path.of(args[0]));
        var report=analyze(Path.of(args[1]),cfg,args.length>=4?AdvancedConfigLoader.load(Path.of(args[3])):AdvancedConfig.defaults(),args.length>=5?PatternConfigLoader.load(Path.of(args[4])):PatternConfig.defaults(),args.length>=6?PerceptionInfoConfigLoader.load(Path.of(args[5])):PerceptionInfoConfig.defaults(),args.length>=7?DynamicsConfigLoader.load(Path.of(args[6])):DynamicsConfig.defaults(),args.length==8?HybridConfigLoader.load(Path.of(args[7])):Profile.defaults());
        Files.write(Path.of(args[2]), report.toJson().getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE_NEW);
    }
}
