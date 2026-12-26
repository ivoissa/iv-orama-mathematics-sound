package com.ivorama.sound.experiment;
import com.ivorama.sound.core.ExperimentConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Set;

/** Strict flat subset of YAML: five required integer scalar keys, optional comments. */
public final class ConfigLoader {
    private ConfigLoader() {}
    public static ExperimentConfig load(Path file)throws IOException{
        var keys=Set.of("fftSize","hopSize","peakCount","maxWavBytes","seed");
        var values=new HashMap<String,Long>();
        for(String raw:Files.readAllLines(file)){
            String line=raw.split("#",2)[0].trim();
            if(line.isEmpty()) continue;
            String[] parts=line.split(":",-1);
            if(parts.length!=2 || !keys.contains(parts[0].trim())) throw new IllegalArgumentException("unknown/malformed config key: "+line);
            String key=parts[0].trim();long value=Long.parseLong(parts[1].trim());
            if(values.putIfAbsent(key,value)!=null) throw new IllegalArgumentException("duplicate config key: "+key);
        }
        if(!values.keySet().equals(keys)) throw new IllegalArgumentException("missing config keys: "+keys.stream().filter(k->!values.containsKey(k)).sorted().collect(java.util.stream.Collectors.toList()));
        return new ExperimentConfig(Math.toIntExact(values.get("fftSize")),Math.toIntExact(values.get("hopSize")),Math.toIntExact(values.get("peakCount")),values.get("maxWavBytes"),values.get("seed"));
    }
}
