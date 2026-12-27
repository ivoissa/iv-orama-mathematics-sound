package com.ivorama.sound.pattern;
import com.ivorama.sound.core.DynamicsConfig;
import java.util.*;

/** Analysis of recorded scalar RMS descriptors and abstract fixed mathematical references. */
public final class DynamicsStudy{
    private DynamicsStudy(){}
    public record Result(String status,int blocks,HiguchiFractalAnalyzer.Result higuchi,OrdinalPatternAnalyzer.Result ordinal,
       RecurrenceAnalyzer.Result recurrence,ControlStats higuchiShuffled,ControlStats ordinalShuffled,List<LogisticMapStudy.Result> logisticReferences){
        public Result{logisticReferences=List.copyOf(logisticReferences);}
    }
    public static Result analyze(double[] values,DynamicsConfig cfg){
        var refs=List.of(LogisticMapStudy.estimate(2.8,.1234567,cfg.logisticBurnIn(),cfg.logisticIterations()),LogisticMapStudy.estimate(4,.1234567,cfg.logisticBurnIn(),cfg.logisticIterations()));
        if(values.length>cfg.maxDynamicBlocks())return new Result("BLOCK_BUDGET_EXCEEDED",values.length,null,null,null,null,null,refs);
        var h=HiguchiFractalAnalyzer.analyze(values,cfg.higuchiMaxScale());
        var o=OrdinalPatternAnalyzer.analyze(values,cfg.ordinalDimension(),cfg.ordinalTieTolerance());
        var r=RecurrenceAnalyzer.analyze(values,cfg.recurrenceDimension(),cfg.recurrenceLag(),cfg.theilerWindow(),cfg.recurrenceRadius());
        ControlStats hs=null,os=null;
        if(h.dimensionEstimate()!=null||o.normalized()!=null){
            var random=new Random(cfg.shuffleSeed());double[] shuffled=values.clone();
            double[] hd=new double[cfg.shuffleTrials()],od=new double[cfg.shuffleTrials()];int hv=0,ov=0;
            for(int t=0;t<cfg.shuffleTrials();t++){
                System.arraycopy(values,0,shuffled,0,values.length);
                for(int i=shuffled.length-1;i>0;i--){int j=random.nextInt(i+1);double tmp=shuffled[i];shuffled[i]=shuffled[j];shuffled[j]=tmp;}
                if(h.dimensionEstimate()!=null){var v=HiguchiFractalAnalyzer.analyze(shuffled,cfg.higuchiMaxScale()).dimensionEstimate();if(v!=null)hd[hv++]=v;}
                if(o.normalized()!=null){var v=OrdinalPatternAnalyzer.analyze(shuffled,cfg.ordinalDimension(),cfg.ordinalTieTolerance()).normalized();if(v!=null)od[ov++]=v;}
            }
            if(hv>0)hs=ControlStats.summarize(hd,hv,h.dimensionEstimate(),true);
            if(ov>0)os=ControlStats.summarize(od,ov,o.normalized(),true);
        }
        return new Result("DESCRIPTIVE_NOT_CHAOS_TEST",values.length,h,o,r,hs,os,refs);
    }
}
