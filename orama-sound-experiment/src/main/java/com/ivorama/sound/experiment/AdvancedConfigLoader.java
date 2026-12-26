package com.ivorama.sound.experiment;
import com.ivorama.sound.core.AdvancedConfig;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class AdvancedConfigLoader {
    private AdvancedConfigLoader(){}
    public static AdvancedConfig load(Path file)throws IOException{
        var keys=Set.of("rmsBlockSeconds","decayFloorDb","minimumDeclineDb","minimumRSquared","minimumPoints","peakThresholdDb","minimumSeparationBins");
        var values=new HashMap<String,String>();
        for(String raw:Files.readAllLines(file)){
            String line=raw.split("#",2)[0].trim();
            if(line.isEmpty())continue;
            String[] parts=line.split(":",-1);
            if(parts.length!=2||!keys.contains(parts[0].trim()))throw new IllegalArgumentException("unknown or malformed key: "+line);
            if(values.putIfAbsent(parts[0].trim(),parts[1].trim())!=null)throw new IllegalArgumentException("duplicate key: "+parts[0]);
        }
        if(!values.keySet().equals(keys))throw new IllegalArgumentException("missing advanced config keys");
        return new AdvancedConfig(Double.parseDouble(values.get("rmsBlockSeconds")),Double.parseDouble(values.get("decayFloorDb")),Double.parseDouble(values.get("minimumDeclineDb")),Double.parseDouble(values.get("minimumRSquared")),Integer.parseInt(values.get("minimumPoints")),Double.parseDouble(values.get("peakThresholdDb")),Integer.parseInt(values.get("minimumSeparationBins")));
    }
}
