package com.ivorama.sound.pattern;
import com.ivorama.sound.core.PatternConfig;
import java.util.*;

/** Compare observed folded ratios against fixed families and identical log-uniform controls. */
public final class RatioControlAnalyzer {
    private RatioControlAnalyzer(){}
    public record Hit(double observedRatio,double nearestReference,double absoluteErrorCents){}
    public record Study(String model,List<Double> references,List<Hit> hits,Double meanErrorCents,ControlStats controls){
        public Study{references=List.copyOf(references);hits=List.copyOf(hits);}
    }
    public record Result(String status,int observations,List<Study> studies){
        public Result{studies=List.copyOf(studies);}
    }
    private static double cents(double ratio){return GoldenRatioModel.signedDistanceCents(ratio,1);}
    private static Hit nearest(double ratio,double[] refs,double[] positions){
        double x=cents(ratio);
        int i=Arrays.binarySearch(positions,x);
        if(i<0){i=-i-1;if(i==positions.length||(i>0&&x-positions[i-1]<=positions[i]-x))i--;}
        return new Hit(ratio,refs[i],Math.abs(x-positions[i]));
    }
    private static void validate(double ratio){
        if(!Double.isFinite(ratio)||ratio<1||ratio>2)throw new IllegalArgumentException("ratio outside [1,2]");
    }
    public static Result analyze(List<Double> ratios,PatternConfig cfg){
        Objects.requireNonNull(ratios);Objects.requireNonNull(cfg);
        if(ratios.size()>32)throw new IllegalArgumentException("at most 32 observed ratios");
        ratios.forEach(RatioControlAnalyzer::validate);
        var models=new LinkedHashMap<String,List<Double>>();
        models.put("GOLDEN_RATIO",List.of(GoldenRatioModel.PHI));
        models.put("FIBONACCI_CONSECUTIVE",FibonacciModel.referenceRatios(cfg.fibonacciMaxIndex()));
        models.put("DISTINCT_PRIME_RATIOS",PrimeModel.referenceRatios(cfg.primeBound()));
        var studies=new ArrayList<Study>();
        for(var entry:models.entrySet()){
            var refs=entry.getValue().stream().distinct().sorted().collect(java.util.stream.Collectors.toList());
            double[] array=refs.stream().mapToDouble(Double::doubleValue).toArray();
            double[] positions=refs.stream().mapToDouble(RatioControlAnalyzer::cents).toArray();
            var hits=ratios.stream().map(r->nearest(r,array,positions)).collect(java.util.stream.Collectors.toList());
            Double mean=hits.isEmpty()?null:hits.stream().mapToDouble(Hit::absoluteErrorCents).average().orElseThrow();
            ControlStats stats=null;
            if(hits.size()>=2){
                // Reset to the same seed for each model: paired reference controls.
                var rng=new Random(cfg.controlSeed());
                double[] controls=new double[cfg.controlTrials()];
                for(int trial=0;trial<controls.length;trial++){
                    double sum=0;
                    for(int i=0;i<ratios.size();i++)sum+=nearest(StrictMath.pow(2,rng.nextDouble()),array,positions).absoluteErrorCents();
                    controls[trial]=sum/ratios.size();
                }
                stats=ControlStats.summarize(controls,controls.length,mean,true);
            }
            studies.add(new Study(entry.getKey(),refs,hits,mean,stats));
        }
        return new Result(ratios.size()>=2?"DESCRIPTIVE_CONTROLS":"INSUFFICIENT_RATIOS",ratios.size(),studies);
    }
}
