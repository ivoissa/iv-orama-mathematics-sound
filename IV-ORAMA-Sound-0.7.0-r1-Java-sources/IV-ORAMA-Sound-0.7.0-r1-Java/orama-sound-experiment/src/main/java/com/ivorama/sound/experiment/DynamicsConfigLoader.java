package com.ivorama.sound.experiment;
import com.ivorama.sound.core.DynamicsConfig;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class DynamicsConfigLoader {
    private DynamicsConfigLoader(){}
    public static DynamicsConfig load(Path file)throws IOException{
        var keys=Set.of("higuchiMaxScale","ordinalDimension","ordinalTieTolerance","recurrenceDimension","recurrenceLag","theilerWindow","recurrenceRadius","maxDynamicBlocks","shuffleTrials","shuffleSeed","logisticBurnIn","logisticIterations","stftSize","stftHop","activePowerFloorDb","maxSpectralFrames");
        var values=new HashMap<String,String>();
        for(String raw:Files.readAllLines(file)){
            String line=raw.split("#",2)[0].trim();
            if(line.isEmpty())continue;
            String[] parts=line.split(":",-1);
            if(parts.length!=2||!keys.contains(parts[0].trim()))throw new IllegalArgumentException("unknown or malformed key: "+line);
            if(values.putIfAbsent(parts[0].trim(),parts[1].trim())!=null)throw new IllegalArgumentException("duplicate key: "+parts[0]);
        }
        if(!values.keySet().equals(keys))throw new IllegalArgumentException("missing dynamics config keys");
        return new DynamicsConfig(i(values,"higuchiMaxScale"),i(values,"ordinalDimension"),d(values,"ordinalTieTolerance"),i(values,"recurrenceDimension"),i(values,"recurrenceLag"),i(values,"theilerWindow"),d(values,"recurrenceRadius"),i(values,"maxDynamicBlocks"),i(values,"shuffleTrials"),Long.parseLong(values.get("shuffleSeed")),i(values,"logisticBurnIn"),i(values,"logisticIterations"),i(values,"stftSize"),i(values,"stftHop"),d(values,"activePowerFloorDb"),i(values,"maxSpectralFrames"));
    }
    private static int i(Map<String,String> m,String k){return Integer.parseInt(m.get(k));}
    private static double d(Map<String,String> m,String k){return Double.parseDouble(m.get(k));}
}
