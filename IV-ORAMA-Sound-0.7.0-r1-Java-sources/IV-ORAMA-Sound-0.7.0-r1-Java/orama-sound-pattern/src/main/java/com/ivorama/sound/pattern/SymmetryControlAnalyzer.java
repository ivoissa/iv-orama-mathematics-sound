package com.ivorama.sound.pattern;
import com.ivorama.sound.core.PatternConfig;
import java.util.*;

public final class SymmetryControlAnalyzer {
    private SymmetryControlAnalyzer(){}
    public record Result(String status,int blocks,Double score,Double contrast,ControlStats controls){}
    public static Result analyze(double[] values,PatternConfig cfg){
        Objects.requireNonNull(values);Objects.requireNonNull(cfg);
        if(values.length<2)return new Result("INSUFFICIENT_BLOCKS",values.length,null,null,null);
        if(values.length>cfg.symmetryMaxBlocks())return new Result("BLOCK_BUDGET_EXCEEDED",values.length,null,null,null);
        double contrast=SymmetryAnalyzer.contrast(values);
        var score=SymmetryAnalyzer.mirrorScore(values);
        if(score.isEmpty())return new Result("NO_MIRROR_ENERGY",values.length,null,contrast,null);
        if(contrast==0)return new Result("NO_CONTRAST",values.length,score.getAsDouble(),contrast,null);
        if(values.length<4)return new Result("INSUFFICIENT_BLOCKS",values.length,score.getAsDouble(),contrast,null);
        var rng=new Random(cfg.controlSeed()^0x5DEECE66DL);
        double[] sample=new double[cfg.controlTrials()],shuffled=values.clone();int valid=0;
        for(int t=0;t<sample.length;t++){
            System.arraycopy(values,0,shuffled,0,values.length);
            for(int i=shuffled.length-1;i>0;i--){int j=rng.nextInt(i+1);double tmp=shuffled[i];shuffled[i]=shuffled[j];shuffled[j]=tmp;}
            var control=SymmetryAnalyzer.mirrorScore(shuffled);
            if(control.isPresent())sample[valid++]=control.getAsDouble();
        }
        if(valid==0)return new Result("NO_VALID_CONTROLS",values.length,score.getAsDouble(),contrast,null);
        return new Result("DESCRIPTIVE_CONTROLS",values.length,score.getAsDouble(),contrast,ControlStats.summarize(sample,valid,score.getAsDouble(),false));
    }
}
