package com.ivorama.sound.lab;
import java.io.*;
import java.nio.*;
import java.nio.file.*;

/** Bounded interleaved PCM16 accumulator. No normalization, resampling or downmixing. */
public final class Pcm16Sink {
    private final int rate,channels,frameBytes,maxBytes;
    private final ByteArrayOutputStream pcm=new ByteArrayOutputStream();
    private boolean truncated;
    public Pcm16Sink(int rate,int channels)throws IOException{
        if(rate<8000||rate>48000||channels<1||channels>2)throw new IOException("PCM : 8–48 kHz, mono ou stéréo uniquement");
        this.rate=rate;this.channels=channels;frameBytes=2*channels;maxBytes=rate*frameBytes*(int)LabImporter.MAX_SECONDS;
    }
    public int rate(){return rate;}
    public int channels(){return channels;}
    public int frames(){return pcm.size()/frameBytes;}
    public boolean truncated(){return truncated;}
    /** Consumes complete frames only. Byte order of the input is explicit. */
    public void append(ByteBuffer source,ByteOrder order)throws IOException{
        if(source.remaining()%frameBytes!=0)throw new IOException("Buffer PCM incomplet");
        int n=Math.min(source.remaining(),maxBytes-pcm.size());
        if(source.remaining()>n)truncated=true;
        ByteBuffer data=source.duplicate().order(order);
        if(order==ByteOrder.LITTLE_ENDIAN){
            byte[] buf=new byte[Math.min(n,8192)];int remaining=n;
            while(remaining>0){int size=Math.min(remaining,buf.length);data.get(buf,0,size);pcm.write(buf,0,size);remaining-=size;}
        }else for(int i=0;i<n;i+=2){short v=data.getShort();pcm.write(v&255);pcm.write((v>>>8)&255);}
    }
    public void writeWav(Path output)throws IOException{
        if(frames()==0)throw new IOException("Aucun échantillon PCM décodé");
        try(var out=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(output,StandardOpenOption.CREATE_NEW)))){
            out.writeBytes("RIFF");le32(out,36+pcm.size());out.writeBytes("WAVEfmt ");le32(out,16);
            le16(out,1);le16(out,channels);le32(out,rate);le32(out,rate*frameBytes);le16(out,frameBytes);le16(out,16);
            out.writeBytes("data");le32(out,pcm.size());pcm.writeTo(out);
        }
    }
    private static void le16(DataOutputStream o,int v)throws IOException{o.writeByte(v);o.writeByte(v>>>8);}
    private static void le32(DataOutputStream o,int v)throws IOException{le16(o,v);le16(o,v>>>16);}
}
