package com.ivorama.sound.lab;

import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/** Platform-independent import routing. The supplied decoder must validate actual encoded audio content. */
public final class AudioImport {
    public static final long MAX_INPUT_BYTES=64L*1024*1024;
    private AudioImport(){}
    public record Decoded(boolean truncated,String format){}
    @FunctionalInterface public interface Mp3Decoder {
        /** Write a new WAV and return whether the decoded sample limit was exceeded. */
        boolean decode(Path source,Path destination,BooleanSupplier cancelled)throws IOException;
        default Decoded decodeWithFormat(Path source,Path destination,BooleanSupplier cancelled)throws IOException{return new Decoded(decode(source,destination,cancelled),"MP3");}
    }
    public static void checkCancelled(BooleanSupplier cancelled)throws InterruptedIOException{
        if(Thread.currentThread().isInterrupted()||cancelled.getAsBoolean())throw new InterruptedIOException("Import annulé");
    }
    public static LabClip load(InputStream in,Path dir,String label,Mp3Decoder decoder,LabClip.Decoder backend,BooleanSupplier cancelled)throws IOException{
        Objects.requireNonNull(decoder);Objects.requireNonNull(backend);Objects.requireNonNull(cancelled);
        if(in==null)throw new IOException("Flux absent");
        Files.createDirectories(dir);
        Path source=Files.createTempFile(dir,"source-",".audio"),decoded=null;
        LabClip clip=null;boolean success=false;
        try{
            MessageDigest hash;
            try{hash=MessageDigest.getInstance("SHA-256");}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
            long count=0;
            try(var out=new DigestOutputStream(Files.newOutputStream(source),hash)){
                byte[] b=new byte[8192];
                for(int n;(n=in.read(b))!=-1;){
                    checkCancelled(cancelled);
                    if(n==0){int v=in.read();if(v<0)break;b[0]=(byte)v;n=1;}
                    count+=n;if(count>MAX_INPUT_BYTES)throw new IOException("Fichier supérieur à 64 Mio");
                    out.write(b,0,n);
                }
            }
            checkCancelled(cancelled);
            if(count==0)throw new IOException("Fichier vide");
            StringBuilder hex=new StringBuilder(64);
            for(byte b:hash.digest()){hex.append(Character.forDigit((b>>>4)&15,16));hex.append(Character.forDigit(b&15,16));}
            boolean wav;
            try(var copied=new DataInputStream(Files.newInputStream(source))){
                byte[] h=new byte[12];if(count>=12)copied.readFully(h);
                wav=count>=12&&h[0]=='R'&&h[1]=='I'&&h[2]=='F'&&h[3]=='F'&&h[8]=='W'&&h[9]=='A'&&h[10]=='V'&&h[11]=='E';
            }
            if(wav){
                try(var copied=Files.newInputStream(source)){clip=LabImporter.load(copied,dir,label);}
            }else{
                decoded=dir.resolve("decoded-"+java.util.UUID.randomUUID()+".wav");
                Decoded result=decoder.decodeWithFormat(source,decoded,cancelled);
                checkCancelled(cancelled);
                try(var copied=Files.newInputStream(decoded)){clip=LabImporter.load(copied,dir,label);}
                clip=new LabClip(clip.file(),clip.label(),clip.report(),new LabClip.InputAudio(hex.toString(),backend,result.truncated(),result.format()));
            }
            checkCancelled(cancelled);success=true;return clip;
        }finally{
            if(!success&&clip!=null)Files.deleteIfExists(clip.file());
            try{Files.deleteIfExists(source);}finally{if(decoded!=null)Files.deleteIfExists(decoded);}
        }
    }
}
