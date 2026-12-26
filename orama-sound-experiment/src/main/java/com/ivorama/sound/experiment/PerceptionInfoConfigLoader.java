package com.ivorama.sound.experiment;
import com.ivorama.sound.core.PerceptionInfoConfig;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class PerceptionInfoConfigLoader {
    private PerceptionInfoConfigLoader(){}
    public static PerceptionInfoConfig load(Path file)throws IOException{
        var keys=Set.of("minimumGridHz","maximumGridHz","maxHarmonic","harmonicToleranceCents","beatMaxHz","lowDb","mediumDb","highDb","shuffleTrials","shuffleSeed","maxInfoBlocks");
        var values=new HashMap<String,String>();
        for(String raw:Files.readAllLines(file)){
            String line=raw.split("#",2)[0].trim();
            if(line.isEmpty())continue;
            String[] parts=line.split(":",-1);
            if(parts.length!=2||!keys.contains(parts[0].trim()))throw new IllegalArgumentException("unknown or malformed key: "+line);
            if(values.putIfAbsent(parts[0].trim(),parts[1].trim())!=null)throw new IllegalArgumentException("duplicate key: "+parts[0]);
        }
        if(!values.keySet().equals(keys))throw new IllegalArgumentException("missing perception/info config keys");
        return new PerceptionInfoConfig(Double.parseDouble(values.get("minimumGridHz")),Double.parseDouble(values.get("maximumGridHz")),Integer.parseInt(values.get("maxHarmonic")),Double.parseDouble(values.get("harmonicToleranceCents")),Double.parseDouble(values.get("beatMaxHz")),Double.parseDouble(values.get("lowDb")),Double.parseDouble(values.get("mediumDb")),Double.parseDouble(values.get("highDb")),Integer.parseInt(values.get("shuffleTrials")),Long.parseLong(values.get("shuffleSeed")),Integer.parseInt(values.get("maxInfoBlocks")));
    }
}
