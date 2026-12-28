package com.ivorama.sound.lab;
import java.nio.file.*;
import java.util.*;
import com.ivorama.sound.spectral.FourierFrame;

/** CLI equivalents of the laboratory synthesis and frame editor. */
public final class SoundLabCli {
    private SoundLabCli(){}
    public static void main(String[] args)throws Exception{
        if(args.length==0)throw new IllegalArgumentException("synth OUTPUT FAMILY BASE_HZ SECONDS COUNT FALLOFF PHASE_SPREAD LAMBDA TREMOLO_HZ DEPTH or fft INPUT OUTPUT CHANNEL POSITION [BIN GAIN PHASE_DEG]... or isolate INPUT OUTPUT CHANNEL POSITION BIN");
        switch(args[0]){
            case "synth" -> {
                if(args.length!=11)throw new IllegalArgumentException("synth OUTPUT FAMILY BASE_HZ SECONDS COUNT FALLOFF PHASE_SPREAD LAMBDA TREMOLO_HZ DEPTH");
                double seconds=Double.parseDouble(args[4]),lambda=Double.parseDouble(args[8]);
                var partials=MathematicalSynth.family(MathematicalSynth.Family.valueOf(args[2]),Integer.parseInt(args[5]),Double.parseDouble(args[6]),Double.parseDouble(args[7]));
                var p=new MathematicalSynth.Parameters(Double.parseDouble(args[3]),seconds,48000,.65,lambda==0?MathematicalSynth.Envelope.CONSTANT:MathematicalSynth.Envelope.EXPONENTIAL,lambda,.02,.08,Double.parseDouble(args[9]),Double.parseDouble(args[10]),partials);
                System.out.println("Gain PCM="+SoundWav.write(Path.of(args[1]),p.sampleRate(),MathematicalSynth.render(p)));
            }
            case "fft","isolate","full" -> {
                boolean isolate=args[0].equals("isolate"),full=args[0].equals("full");
                if(args.length<5||(isolate?args.length!=6:(args.length-5)%3!=0))throw new IllegalArgumentException("Arguments FFT");
                var f=SoundWav.extract(Path.of(args[1]),Integer.parseInt(args[3]),Double.parseDouble(args[4]),16384).frame();
                Map<Integer,FourierFrame.Edit> edits=new HashMap<>();
                if(!isolate)for(int i=5;i<args.length;i+=3)edits.put(Integer.parseInt(args[i]),new FourierFrame.Edit(Double.parseDouble(args[i+1]),Double.parseDouble(args[i+2])));
                int k=isolate?Integer.parseInt(args[5]):0;
                for(var c:f.strongest(8))System.out.printf(Locale.ROOT,"bin=%d hz=%.4f amplitude=%.9f phase=%.3f°%n",c.bin(),c.hz(),c.amplitude(),Math.toDegrees(c.phaseRadians()));
                System.out.println("Gain PCM="+SoundWav.write(Path.of(args[2]),f.sampleRate(),full?SoundWav.reconstructChannel(Path.of(args[1]),Integer.parseInt(args[3]),16384,edits):f.reconstruct(edits,isolate?k:null)));
            }
            default -> throw new IllegalArgumentException("Commande inconnue");
        }
    }
}
