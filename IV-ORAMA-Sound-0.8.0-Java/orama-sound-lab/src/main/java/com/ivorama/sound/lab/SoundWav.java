package com.ivorama.sound.lab;
import java.io.*;
import java.nio.file.*;
import java.util.Map;
import com.ivorama.sound.experiment.Pcm16Wav;
import com.ivorama.sound.spectral.FourierFrame;

/** PCM16 mono writer and bounded Fourier slice adapter. */
public final class SoundWav {
    private SoundWav(){}
    public record Slice(FourierFrame frame,int startFrame,int channel){}
    public static Slice extract(Path file,int channel,double position,int fftSize)throws IOException{
        var pcm=Pcm16Wav.read(file,LabImporter.MAX_BYTES);
        if(channel<0||channel>=pcm.channels().length||!Double.isFinite(position)||position<0||position>1)throw new IllegalArgumentException("Canal ou position");
        int len=Math.min(fftSize,pcm.frames());
        if(len<1)throw new IllegalArgumentException("Fenêtre vide");
        int start=(int)StrictMath.round((pcm.frames()-len)*position);
        double[] samples=new double[len];
        for(int i=0;i<len;i++)samples[i]=pcm.channels()[channel][start+i]/32768.0;
        return new Slice(new FourierFrame(samples,pcm.sampleRate(),fftSize),start,channel);
    }
    public static double[] reconstructChannel(Path file,int channel,int fftSize,Map<Integer,FourierFrame.Edit> edits)throws IOException{
        var pcm=Pcm16Wav.read(file,LabImporter.MAX_BYTES);
        if(channel<0||channel>=pcm.channels().length||pcm.seconds()>60||pcm.sampleRate()<8000||pcm.sampleRate()>48000)throw new IllegalArgumentException("Canal ou durée");
        short[] original=pcm.channels()[channel];double[] x=new double[original.length];
        for(int i=0;i<x.length;i++)x[i]=original[i]/32768.0;
        return FourierFrame.reconstructSignal(x,pcm.sampleRate(),fftSize,edits);
    }
    /** Returns explicitly applied gain (1 unless overload); output file must be new or caller-owned. */
    public static double write(Path file,int rate,double[] samples)throws IOException{
        if(rate<8000||rate>48000||samples==null||samples.length<1||samples.length>rate*60)throw new IllegalArgumentException("PCM hors limites");
        double peak=0;for(double v:samples){if(!Double.isFinite(v))throw new IllegalArgumentException("PCM non fini");peak=Math.max(peak,Math.abs(v));}
        double gain=peak>1.00000000001?.95/peak:1;
        try(var out=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(file,StandardOpenOption.CREATE_NEW)))){
            out.writeBytes("RIFF");le32(out,36+samples.length*2);out.writeBytes("WAVEfmt ");le32(out,16);
            le16(out,1);le16(out,1);le32(out,rate);le32(out,rate*2);le16(out,2);le16(out,16);
            out.writeBytes("data");le32(out,samples.length*2);
            for(double v:samples)le16(out,(int)Math.max(-32768,Math.min(32767,StrictMath.round(v*gain*32768))));
        }
        return gain;
    }
    private static void le16(DataOutputStream o,int v)throws IOException{o.writeByte(v);o.writeByte(v>>>8);}
    private static void le32(DataOutputStream o,int v)throws IOException{le16(o,v);le16(o,v>>>16);}
    /** Audible diagnostic: repeat a slice, normalize only this preview to 40% peak, fade endpoints. */
    public static double[] preview(double[] samples,int rate){
        if(samples==null||samples.length<1||rate<8000||rate>48000)throw new IllegalArgumentException("Preview");
        int length=Math.max(samples.length,rate*2),fade=Math.max(1,rate/50);
        double peak=0;for(double v:samples){if(!Double.isFinite(v))throw new IllegalArgumentException("Preview");peak=Math.max(peak,Math.abs(v));}
        double[] out=new double[length];if(peak==0)return out;
        for(int i=0;i<length;i++)out[i]=.4*(samples[i%samples.length]/peak)*Math.min(1,Math.min(i,length-1-i)/(double)fade);
        return out;
    }
}
