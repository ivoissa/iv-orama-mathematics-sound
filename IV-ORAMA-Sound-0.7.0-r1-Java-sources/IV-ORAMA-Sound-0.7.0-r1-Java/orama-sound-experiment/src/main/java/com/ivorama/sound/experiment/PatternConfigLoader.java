package com.ivorama.sound.experiment;
import com.ivorama.sound.core.PatternConfig;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class PatternConfigLoader {
    private PatternConfigLoader(){}
    public static PatternConfig load(Path file)throws IOException{
        var keys=Set.of("fibonacciMaxIndex","primeBound","controlTrials","controlSeed","symmetryMaxBlocks","zetaTerms");
        var values=new HashMap<String,Long>();
        for(String raw:Files.readAllLines(file)){
            String line=raw.split("#",2)[0].trim();
            if(line.isEmpty())continue;
            String[] parts=line.split(":",-1);
            if(parts.length!=2||!keys.contains(parts[0].trim()))throw new IllegalArgumentException("unknown or malformed pattern key: "+line);
            if(values.putIfAbsent(parts[0].trim(),Long.parseLong(parts[1].trim()))!=null)throw new IllegalArgumentException("duplicate pattern key: "+parts[0]);
        }
        if(!values.keySet().equals(keys))throw new IllegalArgumentException("missing pattern config keys");
        return new PatternConfig(Math.toIntExact(values.get("fibonacciMaxIndex")),Math.toIntExact(values.get("primeBound")),Math.toIntExact(values.get("controlTrials")),values.get("controlSeed"),Math.toIntExact(values.get("symmetryMaxBlocks")),Math.toIntExact(values.get("zetaTerms")));
    }
}
