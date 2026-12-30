package com.ivorama.sound.lab;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

/** Java desktop adapter: invokes installed FFmpeg/ffprobe with argument lists, no shell. */
public final class DesktopMp3Decoder implements AudioImport.Mp3Decoder {
    private static String executable(String key,String fallback){String s=System.getenv(key);return s==null||s.isBlank()?fallback:s;}
    @Override public boolean decode(Path source,Path destination,BooleanSupplier cancelled)throws IOException{
        return decodeWithFormat(source,destination,cancelled).truncated();
    }
    @Override public AudioImport.Decoded decodeWithFormat(Path source,Path destination,BooleanSupplier cancelled)throws IOException{
        Path work=Files.createTempDirectory(destination.getParent(),"ffmpeg-");
        try{
            Path probe=work.resolve("probe.txt"),err=work.resolve("stderr.txt"),raw=work.resolve("decoded.pcm");
            run(List.of(executable("ORAMA_FFPROBE","ffprobe"),"-v","error","-select_streams","a:0","-show_entries","stream=codec_name,sample_rate,channels","-of","default=noprint_wrappers=1",source.toString()),probe,err,cancelled);
            if(Files.size(probe)>8192)throw new IOException("Métadonnées audio excessives");
            Map<String,String> fmt=new HashMap<>();
            for(String line:Files.readAllLines(probe)){int k=line.indexOf('=');if(k>0)fmt.put(line.substring(0,k),line.substring(k+1));}
            String codec=fmt.get("codec_name");
            if(codec==null||!Set.of("mp3","flac","aac","vorbis","opus").contains(codec))throw new IOException("Format non pris en charge");
            int rate,channels;
            try{rate=Integer.parseInt(fmt.get("sample_rate"));channels=Integer.parseInt(fmt.get("channels"));}catch(RuntimeException e){throw new IOException("Format audio invalide",e);}
            Pcm16Sink sink=new Pcm16Sink(rate,channels);
            run(List.of(executable("ORAMA_FFMPEG","ffmpeg"),"-nostdin","-v","error","-xerror","-i",source.toString(),"-map","0:a:0","-vn","-sn","-dn","-t","61","-c:a","pcm_s16le","-f","s16le","-n",raw.toString()),work.resolve("stdout.txt"),err,cancelled);
            if(Files.size(raw)>rate*channels*2L*62)throw new IOException("Sortie PCM excessive");
            try(var in=Files.newInputStream(raw)){
                byte[] b=new byte[8192];int n;
                while((n=in.readNBytes(b,0,b.length))>0){AudioImport.checkCancelled(cancelled);sink.append(ByteBuffer.wrap(b,0,n),ByteOrder.LITTLE_ENDIAN);if(sink.truncated())break;}
            }
            AudioImport.checkCancelled(cancelled);sink.writeWav(destination);return new AudioImport.Decoded(sink.truncated(),codec.toUpperCase(Locale.ROOT));
        }finally{
            try(var paths=Files.list(work)){for(Path p:paths.toArray(Path[]::new))Files.deleteIfExists(p);}
            Files.deleteIfExists(work);
        }
    }
    private static void run(List<String> cmd,Path stdout,Path stderr,BooleanSupplier cancelled)throws IOException{
        Process p;
        try{p=new ProcessBuilder(cmd).redirectOutput(stdout.toFile()).redirectError(stderr.toFile()).start();}
        catch(IOException e){throw new IOException("FFmpeg/ffprobe introuvable : installer FFmpeg sur le PC",e);}
        try{
            long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(120);
            while(!p.waitFor(100,TimeUnit.MILLISECONDS)){
                AudioImport.checkCancelled(cancelled);
                if(System.nanoTime()>deadline)throw new IOException("Décodage audio trop long");
                if(Files.exists(stderr)&&Files.size(stderr)>65536)throw new IOException("Trop d'erreurs de décodage");
            }
            AudioImport.checkCancelled(cancelled);
            if(p.exitValue()!=0)throw new IOException("Audio invalide ou erreur FFmpeg (code "+p.exitValue()+")");
        }catch(InterruptedException e){Thread.currentThread().interrupt();throw new InterruptedIOException("Décodage interrompu");}
        finally{if(p.isAlive()){p.destroyForcibly();try{p.waitFor(2,TimeUnit.SECONDS);}catch(InterruptedException e){Thread.currentThread().interrupt();}}}
    }
}
