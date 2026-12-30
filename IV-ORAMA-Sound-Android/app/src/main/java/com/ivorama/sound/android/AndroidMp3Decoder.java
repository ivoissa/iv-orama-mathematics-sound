package com.ivorama.sound.android;

import android.media.AudioFormat;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import com.ivorama.sound.lab.AudioImport;
import com.ivorama.sound.lab.Pcm16Sink;
import java.io.*;
import java.nio.*;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

/** Local platform decoder. No network, normalization, downmixing or resampling. */
public final class AndroidMp3Decoder implements AudioImport.Mp3Decoder {
    private static final long WAIT_US=10_000;
    private static final long STALL_NS=TimeUnit.SECONDS.toNanos(10),TOTAL_NS=TimeUnit.SECONDS.toNanos(120);
    private static final java.util.Map<String,String> FORMATS=java.util.Map.of("audio/mpeg","MP3","audio/flac","FLAC","audio/mp4a-latm","AAC","audio/aac","AAC","audio/vorbis","VORBIS","audio/opus","OPUS");
    @Override public boolean decode(Path source,Path destination,BooleanSupplier cancelled)throws IOException{
        return decodeWithFormat(source,destination,cancelled).truncated();
    }
    @Override public AudioImport.Decoded decodeWithFormat(Path source,Path destination,BooleanSupplier cancelled)throws IOException{
        MediaExtractor extractor=new MediaExtractor();
        MediaCodec codec=null;boolean started=false;
        try{
            AudioImport.checkCancelled(cancelled);
            // A private cache file need not be readable by the media service; use a seekable descriptor.
            try(FileInputStream in=new FileInputStream(source.toFile())){
                extractor.setDataSource(in.getFD());
            }
            int track=-1;MediaFormat input=null;
            for(int i=0;i<extractor.getTrackCount();i++){
                MediaFormat f=extractor.getTrackFormat(i);
                if(f.getString(MediaFormat.KEY_MIME)!=null&&FORMATS.containsKey(f.getString(MediaFormat.KEY_MIME))){track=i;input=f;break;}
            }
            if(track<0||input==null)throw new IOException("Format non pris en charge : WAV PCM16, MP3, FLAC, AAC, Vorbis, Opus");
            // Refuse unsupported channel counts/rates rather than silently changing the signal.
            int inputRate=input.getInteger(MediaFormat.KEY_SAMPLE_RATE),inputChannels=input.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
            if(inputRate<8000||inputRate>48000||inputChannels<1||inputChannels>2)throw new IOException("Audio : mono/stéréo, 8–48 kHz uniquement");
            extractor.selectTrack(track);
            input.setInteger(MediaFormat.KEY_PCM_ENCODING,AudioFormat.ENCODING_PCM_16BIT);
            String mime=input.getString(MediaFormat.KEY_MIME);
            codec=MediaCodec.createDecoderByType(mime);
            codec.configure(input,null,null,0);codec.start();started=true;
            MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
            Pcm16Sink sink=null;
            boolean inputEnded=false,outputEnded=false;
            long lastPts=0,begin=System.nanoTime(),lastProgress=begin;
            while(!outputEnded&&(sink==null||!sink.truncated())){
                AudioImport.checkCancelled(cancelled);
                long now=System.nanoTime();
                if(now-begin>TOTAL_NS||now-lastProgress>STALL_NS)throw new IOException("Décodage audio bloqué ou trop long");
                boolean progressed=false;
                if(!inputEnded){
                    int index=codec.dequeueInputBuffer(WAIT_US);
                    if(index>=0){
                        ByteBuffer b=codec.getInputBuffer(index);
                        if(b==null)throw new IOException("Buffer d'entrée absent");
                        b.clear();
                        long sampleSize=extractor.getSampleSize();
                        if(sampleSize>b.remaining())throw new IOException("Trame audio trop grande");
                        int n=sampleSize<0?-1:extractor.readSampleData(b,0);
                        if(n<0){
                            codec.queueInputBuffer(index,0,0,lastPts,MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputEnded=true;
                        }else{
                            if(n>b.capacity()||(extractor.getSampleFlags()&MediaExtractor.SAMPLE_FLAG_ENCRYPTED)!=0)
                                throw new IOException("Trame audio invalide ou protégée");
                            long pts=extractor.getSampleTime();
                            if(pts<0)throw new IOException("Horodatage audio invalide");
                            lastPts=pts;
                            codec.queueInputBuffer(index,0,n,pts,0);
                            extractor.advance();
                        }
                        progressed=true;
                    }
                }
                int index=codec.dequeueOutputBuffer(info,WAIT_US);
                if(index==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){
                    sink=checkFormat(codec.getOutputFormat(),sink,inputRate,inputChannels);progressed=true;
                }else if(index>=0){
                    try{
                        if(info.size>0&&(info.flags&MediaCodec.BUFFER_FLAG_CODEC_CONFIG)==0){
                            sink=checkFormat(codec.getOutputFormat(index),sink,inputRate,inputChannels);
                            ByteBuffer out=codec.getOutputBuffer(index);
                            if(out==null||info.offset<0||info.size<0||(long)info.offset+info.size>out.capacity())throw new IOException("Buffer PCM invalide");
                            ByteBuffer data=out.duplicate();data.clear();data.position(info.offset);data.limit(info.offset+info.size);
                            sink.append(data,ByteOrder.nativeOrder());
                        }
                        outputEnded=(info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0;
                        progressed=true;
                    }finally{codec.releaseOutputBuffer(index,false);}
                }
                if(progressed)lastProgress=System.nanoTime();
            }
            AudioImport.checkCancelled(cancelled);
            if(sink==null)throw new IOException("Aucune sortie PCM du décodeur");
            sink.writeWav(destination);return new AudioImport.Decoded(sink.truncated(),FORMATS.get(mime));
        }catch(RuntimeException e){throw new IOException("Décodage audio impossible : "+e.getMessage(),e);}
        finally{
            try{
                if(codec!=null){
                    try{if(started)codec.stop();}catch(RuntimeException ignored){}
                    finally{try{codec.release();}catch(RuntimeException ignored){}}
                }
            }finally{extractor.release();}
        }
    }
    private static Pcm16Sink checkFormat(MediaFormat format,Pcm16Sink sink,int expectedRate,int expectedChannels)throws IOException{
        int encoding=format.containsKey(MediaFormat.KEY_PCM_ENCODING)?format.getInteger(MediaFormat.KEY_PCM_ENCODING):AudioFormat.ENCODING_PCM_16BIT;
        int rate=format.getInteger(MediaFormat.KEY_SAMPLE_RATE),channels=format.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
        if(encoding!=AudioFormat.ENCODING_PCM_16BIT||rate!=expectedRate||channels!=expectedChannels)
            throw new IOException("Le décodeur a fourni un format PCM différent : import refusé");
        if(sink==null)return new Pcm16Sink(rate,channels);
        if(sink.rate()!=rate||sink.channels()!=channels)throw new IOException("Changement de format au milieu du flux");
        return sink;
    }
}
