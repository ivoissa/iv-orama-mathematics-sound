package com.ivorama.sound.lab;

import com.ivorama.sound.core.ExperimentConfig;
import com.ivorama.sound.experiment.ExperimentRunner;
import com.ivorama.sound.experiment.Pcm16Wav;
import java.io.*;
import java.nio.file.*;

/** Bounded, read-only ingestion. Caller owns the stream and private destination directory. */
public final class LabImporter {
    public static final long MAX_BYTES=16L*1024*1024;
    public static final double MAX_SECONDS=60;
    private LabImporter(){}
    public static LabClip load(InputStream in,Path privateDirectory,String label)throws IOException{
        if(in==null)throw new IOException("Flux absent");
        if(label==null||label.isBlank())label="WAV importé";
        label=label.replaceAll("[\\p{Cntrl}]"," ");
        if(label.isBlank())label="WAV importé";
        if(label.length()>160)label=label.substring(0,160);
        Files.createDirectories(privateDirectory);
        Path file=Files.createTempFile(privateDirectory,"clip-",".wav");
        boolean keep=false;
        try{
            try(var out=Files.newOutputStream(file)){
                byte[] buf=new byte[8192];long count=0;int n;
                while((n=in.read(buf))!=-1){
                    interrupted();
                    if(n==0){int b=in.read();if(b==-1)break;count++;if(count>MAX_BYTES)throw new IOException("WAV supérieur à 16 Mio");out.write(b);continue;}
                    count+=n;if(count>MAX_BYTES)throw new IOException("WAV supérieur à 16 Mio");out.write(buf,0,n);
                }
            }
            interrupted();
            // The existing strict reader validates actual PCM, not the filename or MIME type.
            validatePlayable(file);
            var report=ExperimentRunner.analyze(file,new ExperimentConfig(16384,8192,5,MAX_BYTES,42));
            interrupted();
            var result=new LabClip(file,label,report);keep=true;return result;
        }finally{if(!keep)Files.deleteIfExists(file);}
    }
    private static void validatePlayable(Path file)throws IOException{
        var pcm=Pcm16Wav.read(file,MAX_BYTES);
        if(pcm.channels().length>2||pcm.sampleRate()<8000||pcm.sampleRate()>48000||pcm.seconds()>MAX_SECONDS)
            throw new IOException("Laboratoire : PCM16 mono/stéréo, 8–48 kHz, maximum 60 s");
    }
    private static void interrupted()throws InterruptedIOException{
        if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("Import interrompu");
    }
}
