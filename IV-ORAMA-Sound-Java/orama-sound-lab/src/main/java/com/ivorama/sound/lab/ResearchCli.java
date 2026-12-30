package com.ivorama.sound.lab;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.StandardOpenOption;

public final class ResearchCli {
    private ResearchCli(){}
    public static void main(String[] args)throws Exception{
        if(args.length==0)throw new IllegalArgumentException("Voir README : analyse | excerpt | compare | stft | oscillator | forced | modal | fm | walk | fractal | plate | fit");
        int rate=24000;
        switch(args[0]){
            case "analyse" -> {
                if(args.length!=5)throw new IllegalArgumentException("analyse file.wav channel start seconds");
                var a=ResearchSound.excerpt(Path.of(args[1]),Integer.parseInt(args[2]),Double.parseDouble(args[3]),Double.parseDouble(args[4]));
                System.out.println(ResearchSound.measure(a.samples(),a.rate()));System.out.println(ResearchSound.pitch(a.samples(),a.rate()));System.out.println(ResearchSound.tonality(a.samples(),a.rate()));System.out.println(ResearchSound.tempo(a.samples(),a.rate()));
                for(var b:ResearchSound.blocks(a.samples(),a.rate(),.5))System.out.println(b);
                var s=ResearchSound.spectrogram(a.samples(),a.rate(),2048);System.out.println("STFT: "+s.db().length+" x "+s.db()[0].length+" hop="+s.hop());
            }
            case "excerpt","stft" -> {
                if(args.length!=6)throw new IllegalArgumentException("excerpt|stft input.wav channel start seconds output");
                var a=ResearchSound.excerpt(Path.of(args[1]),Integer.parseInt(args[2]),Double.parseDouble(args[3]),Double.parseDouble(args[4]));
                if(args[0].equals("excerpt"))SoundWav.write(Path.of(args[5]),a.rate(),a.samples());
                else {var s=ResearchSound.spectrogram(a.samples(),a.rate(),2048);
                    try(var out=Files.newBufferedWriter(Path.of(args[5]),StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW)){
                        out.write("time_seconds,frequency_hz,dbfs\n");
                        for(int t=0;t<s.db().length;t++)for(int k=0;k<s.db()[t].length;k++)out.write(t*s.hop()/(double)s.rate()+","+k*s.rate()/(double)s.fft()+","+s.db()[t][k]+"\n");
                    }
                }
            }
            case "compare" -> {
                if(args.length!=3)throw new IllegalArgumentException("compare a.wav b.wav");
                var a=ResearchSound.excerpt(Path.of(args[1]),0,0,60);var b=ResearchSound.excerpt(Path.of(args[2]),0,0,60);
                var ma=ResearchSound.measure(a.samples(),a.rate());var mb=ResearchSound.measure(b.samples(),b.rate());
                System.out.println("A "+ma);System.out.println("B "+mb);System.out.println("B-A RMS="+(mb.rms()-ma.rms())+" peak="+(mb.peak()-ma.peak()));
            }
            case "fit" -> System.out.println(ResearchSound.fit(rate,Double.parseDouble(args[1]),Double.parseDouble(args[2]),Double.parseDouble(args[3])));
            case "plate" -> {
                var p=new ResearchSound.Plate(.3,.3,.001,69e9,2700,.33);var m=p.nearest(Double.parseDouble(args[1]));
                System.out.println("Mode "+m[0]+","+m[1]+": "+p.frequency(m[0],m[1])+" Hz");
                StringBuilder csv=new StringBuilder("x,y,z\n");
                for(int y=0;y<=80;y++)for(int x=0;x<=80;x++)csv.append(x/80.0).append(',').append(y/80.0).append(',').append(ResearchSound.surface(p,m[0],m[1],x/80.0,y/80.0,Double.parseDouble(args[2]))).append('\n');
                Files.write(Path.of(args[3]),csv.toString().getBytes(StandardCharsets.UTF_8),StandardOpenOption.CREATE_NEW);
            }
            default -> {
                Path output=Path.of(args[1]);double hz=Double.parseDouble(args[2]);double gamma=args.length>3?Double.parseDouble(args[3]):2;
                double[] x=switch(args[0]){
                    case "oscillator"->ResearchSound.oscillator(rate,4,hz,gamma);
                    case "forced"->ResearchSound.forced(rate,4,hz,gamma,hz,10000);
                    case "modal"->ResearchSound.modal(rate,4,hz,gamma,new double[]{1,2.01,3.8},new double[]{1,.4,.2});
                    case "fm"->ResearchSound.fm(rate,4,hz,hz/2,gamma);
                    case "echo"->ResearchSound.echo(ResearchSound.fm(rate,4,hz,hz/2,gamma),rate,.18,.45);
                    case "walk"->ResearchSound.walk(rate,24,(long)gamma,hz);
                    case "fractal"->ResearchSound.fractal(rate,(int)gamma,hz);
                    default->throw new IllegalArgumentException("Commande inconnue");
                };
                System.out.println("Gain PCM="+SoundWav.write(output,rate,x)+" "+ResearchSound.measure(x,rate));
            }
        }
    }
}
