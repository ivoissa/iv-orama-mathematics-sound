package com.ivorama.sound.lab;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

/** Import/analyze WAV or MP3. Optionally keep decoded WAV for Fourier CLI. */
public final class DesktopAudioCli {
    private DesktopAudioCli(){}
    public static void main(String[] args)throws Exception{
        if(args.length!=2&&args.length!=3)throw new IllegalArgumentException("Usage: DesktopAudioCli input.wav|mp3|flac|m4a|ogg|opus report.json [decoded.wav]");
        Path source=Path.of(args[0]),report=Path.of(args[1]);
        if(Files.exists(report)||(args.length==3&&Files.exists(Path.of(args[2]))))throw new FileAlreadyExistsException("Sortie existante");
        Path dir=Files.createTempDirectory("orama-import-");
        LabClip clip=null;
        try(InputStream in=Files.newInputStream(source)){
            Path filename=source.getFileName();
            clip=AudioImport.load(in,dir,filename==null?"Audio":filename.toString(),new DesktopMp3Decoder(),LabClip.Decoder.DESKTOP_FFMPEG,()->false);
            Files.write(report,clip.analysisJson().getBytes(StandardCharsets.UTF_8),StandardOpenOption.CREATE_NEW);
            if(args.length==3)Files.copy(clip.file(),Path.of(args[2]));
            System.out.printf(java.util.Locale.ROOT,"Analyse %.3f s • %d Hz • %d canal(aux)%n",clip.report().durationSeconds(),clip.report().sampleRate(),clip.report().channels());
            if(clip.inputAudio()!=null&&clip.inputAudio().truncated())System.out.println("Audio encodé : seules les 60 premières secondes décodées ont été analysées.");
        }finally{if(clip!=null)Files.deleteIfExists(clip.file());Files.deleteIfExists(dir);}
    }
}
