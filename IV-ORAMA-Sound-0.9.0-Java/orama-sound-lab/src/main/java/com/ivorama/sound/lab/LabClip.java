package com.ivorama.sound.lab;
import com.ivorama.sound.experiment.ExperimentReport;
import java.nio.file.Path;
import java.util.Objects;

/** Private PCM WAV copy (direct or decoded MP3), analysis, and compressed-source provenance. */
public record LabClip(Path file,String label,ExperimentReport report,InputAudio inputAudio) {
    public enum Decoder { ANDROID_MEDIACODEC, DESKTOP_FFMPEG }
    public record InputAudio(String originalSha256,Decoder decoder,boolean truncated){
        public InputAudio{
            Objects.requireNonNull(decoder);
            if(originalSha256==null||!originalSha256.matches("[0-9a-f]{64}"))throw new IllegalArgumentException("SHA-256 source invalide");
        }
    }
    public LabClip(Path file,String label,ExperimentReport report){this(file,label,report,null);}
    public LabClip{
        Objects.requireNonNull(file);Objects.requireNonNull(label);Objects.requireNonNull(report);
        if(label.length()>160||label.isBlank())throw new IllegalArgumentException("Invalid label");
    }
    /** Existing WAV schema unchanged; MP3 adds provenance, not altered mathematical measures. */
    public String analysisJson(){
        String original=report.toJson();
        if(inputAudio==null)return original;
        return "{\n\"inputAudio\":{\"format\":\"MP3\",\"originalSha256\":\""+inputAudio.originalSha256()+"\",\"decoder\":\""+inputAudio.decoder().name()+"\",\"truncatedToFirst60DecodedSeconds\":"+inputAudio.truncated()+"},\n"+original.substring(1);
    }
}
