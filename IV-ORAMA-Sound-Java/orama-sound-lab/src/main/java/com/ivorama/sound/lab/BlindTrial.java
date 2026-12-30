package com.ivorama.sound.lab;

import java.time.Instant;
import java.util.*;
import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

/** One single-listener A/B trial. State changes only on UI thread. No automatic perceptual score. */
public final class BlindTrial {
    public enum Side { A,B }
    public enum Preference { A,B,EQUAL,UNDETERMINED }
    public record Ratings(Integer pleasantness,Integer harmony,Integer smoothness,Integer temporalCoherence,Integer technicalQuality) {
        public Ratings{for(Integer v:new Integer[]{pleasantness,harmony,smoothness,temporalCoherence,technicalQuality})
            if(v!=null&&(v<1||v>7))throw new IllegalArgumentException("Notes de 1 à 7 ou indéterminé");}
    }
    private final String id=UUID.randomUUID().toString();
    private final LabClip a,b;
    private final EnumSet<Side> completed=EnumSet.noneOf(Side.class);
    private final List<Side> playbackOrder=new ArrayList<>();
    private boolean closed;
    public BlindTrial(LabClip first,LabClip second,Random order){
        Objects.requireNonNull(first);Objects.requireNonNull(second);Objects.requireNonNull(order);
        if(first.report().sha256().equals(second.report().sha256()))throw new IllegalArgumentException("Deux fichiers distincts sont nécessaires");
        boolean swap=order.nextBoolean();a=swap?second:first;b=swap?first:second;
    }
    /** For transport only; never render filenames, report, or duration in blind UI. */
    public Path playbackFile(Side side){return clip(side).file();}
    private LabClip clip(Side side){return Objects.requireNonNull(side)==Side.A?a:b;}
    public boolean played(Side side){return completed.contains(Objects.requireNonNull(side));}
    public void markCompleted(Side side){checkOpen();completed.add(Objects.requireNonNull(side));playbackOrder.add(side);}
    public boolean ready(){return !closed&&completed.size()==2;}
    public boolean closed(){return closed;}
    private void checkOpen(){if(closed)throw new IllegalStateException("Session clôturée");}
    /** Commit atomically before revealing identities; no partial trial if save fails. */
    public Path finish(Path sessions,Ratings ratingA,Ratings ratingB,Preference preference)throws IOException{
        checkOpen();if(!ready())throw new IllegalStateException("Écouter intégralement A et B avant de voter");
        Objects.requireNonNull(ratingA);Objects.requireNonNull(ratingB);Objects.requireNonNull(preference);
        Files.createDirectories(sessions);Path target=sessions.resolve("trial-"+id+".csv");
        Path temp=Files.createTempFile(sessions,"pending-",".tmp");
        try{
            String header="protocol_id,session_id,completed_utc,side,source_sha256,duration_seconds,rms_dbfs,device_level_uncontrolled,playback_linear_gain,completed_playback_order,pleasantness_1_7,harmony_1_7,smoothness_1_7,temporal_coherence_1_7,technical_quality_1_7,preference,engine_version,fft_size,hop_size,max_wav_bytes,harmonicity_weight,minimum_candidate_coverage,minimum_secondary_power,input_format,original_input_sha256,decoder,decoded_prefix_limited\n";
            String timestamp=Instant.now().toString();
            Files.write(temp,(header+row(timestamp,Side.A,ratingA,preference)+row(timestamp,Side.B,ratingB,preference)).getBytes(StandardCharsets.UTF_8));
            // Same directory; ATOMIC_MOVE deliberately fails closed if not supported.
            Files.move(temp,target,StandardCopyOption.ATOMIC_MOVE);
            closed=true;return target;
        }finally{Files.deleteIfExists(temp);}
    }
    private String row(String timestamp,Side side,Ratings r,Preference pref){
        var rep=clip(side).report();var p=rep.hybrid().result().profile();
        String order=String.join("|",playbackOrder.stream().map(Enum::name).collect(java.util.stream.Collectors.toList()));
        return String.join(",","ORAMA_AB_V1",id,timestamp,side.name(),rep.sha256(),Double.toString(rep.durationSeconds()),value(rep.rmsDbfs()),"true","0.5",order,
            value(r.pleasantness()),value(r.harmony()),value(r.smoothness()),value(r.temporalCoherence()),value(r.technicalQuality()),pref.name(),"0.15.1-candidate",
            Integer.toString(rep.config().fftSize()),Integer.toString(rep.config().hopSize()),Long.toString(rep.config().maxWavBytes()),Double.toString(p.harmonicityWeight()),Double.toString(p.minimumCandidateCoverage()),Double.toString(p.minimumSecondaryPower()),
            clip(side).inputAudio()==null?"WAV":clip(side).inputAudio().format(),
            clip(side).inputAudio()==null?rep.sha256():clip(side).inputAudio().originalSha256(),
            clip(side).inputAudio()==null?"NONE":clip(side).inputAudio().decoder().name(),
            Boolean.toString(clip(side).inputAudio()!=null&&clip(side).inputAudio().truncated()))+"\n";
    }
    private static String value(Object v){return v==null?"":v.toString();}
    public LabClip reveal(Side side){if(!closed)throw new IllegalStateException("Résultats masqués avant la clôture");return clip(side);}
}
