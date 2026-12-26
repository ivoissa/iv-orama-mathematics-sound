package com.ivorama.sound.experiment;
import com.ivorama.sound.evaluation.HybridEvaluator.Profile;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
public final class HybridConfigLoader {
    private HybridConfigLoader(){}
    public static Profile load(Path file)throws IOException{
        var keys=Set.of("harmonicityWeight","minimumCandidateCoverage","minimumSecondaryPower");
        var values=new HashMap<String,Double>();
        for(String raw:Files.readAllLines(file)){
            String line=raw.split("#",2)[0].trim();
            if(line.isEmpty())continue;
            String[] parts=line.split(":",-1);
            if(parts.length!=2||!keys.contains(parts[0].trim()))throw new IllegalArgumentException("unknown or malformed key: "+line);
            if(values.putIfAbsent(parts[0].trim(),Double.parseDouble(parts[1].trim()))!=null)throw new IllegalArgumentException("duplicate key: "+parts[0]);
        }
        if(!values.keySet().equals(keys))throw new IllegalArgumentException("missing hybrid config keys");
        return new Profile(values.get("harmonicityWeight"),values.get("minimumCandidateCoverage"),values.get("minimumSecondaryPower"));
    }
}
