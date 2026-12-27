package com.ivorama.sound.harmony;
import com.ivorama.sound.core.*;
import java.util.*;

/** Power-weighted integer-grid fit; a candidate grid is not a measured fundamental. */
public final class HarmonicityAnalyzer {
    private HarmonicityAnalyzer(){}
    public record Match(double frequencyHz,int harmonic,double errorCents,double powerFraction){}
    public record Result(String status,int partialCount,double candidateCoverage,Double gridHz,
        int matchedCount,Double fractionOfCandidatePowerMatched,Double fractionOfTotalPowerMatched,
        Double fractionOfOtherCandidatePowerMatched,List<Match> matches){
        public Result{matches=List.copyOf(matches);}
    }
    public static Result analyze(List<SpectralPartial> peaks,double binWidth,PerceptionInfoConfig cfg){
        Checks.positive("binWidth",binWidth);Objects.requireNonNull(peaks);Objects.requireNonNull(cfg);
        if(peaks.size()>32)throw new IllegalArgumentException("too many peaks");
        double total=peaks.stream().mapToDouble(SpectralPartial::powerFraction).sum();
        if(total>1+1e-10)throw new IllegalArgumentException("overlapping or invalid peak powers");
        if(peaks.size()<2)return new Result("INSUFFICIENT_PARTIALS",peaks.size(),total,null,0,null,null,null,List.of());
        double best=-1,grid=0;List<Match> selected=List.of();
        for(SpectralPartial seed:peaks)for(int n=1;n<=cfg.maxHarmonic();n++){
            double f0=seed.frequencyHz()/n;
            if(f0<cfg.minimumGridHz()||f0>cfg.maximumGridHz())continue;
            var distinct=new TreeMap<Integer,Match>();
            for(SpectralPartial p:peaks){
                long hn=Math.round(p.frequencyHz()/f0);
                if(hn<1||hn>cfg.maxHarmonic())continue;
                double ideal=hn*f0;
                double cents=1200*StrictMath.log(p.frequencyHz()/ideal)/StrictMath.log(2);
                // one bin or cents threshold, capped at a quarter grid spacing to prevent overlap
                double tol=Math.min(f0/4,Math.max(binWidth,ideal*(StrictMath.pow(2,cfg.harmonicToleranceCents()/1200)-1)));
                if(Math.abs(p.frequencyHz()-ideal)>tol)continue;
                var m=new Match(p.frequencyHz(),(int)hn,cents,p.powerFraction());
                var old=distinct.get((int)hn);
                if(old==null||m.powerFraction()>old.powerFraction()||(m.powerFraction()==old.powerFraction()&&Math.abs(cents)<Math.abs(old.errorCents())))
                    distinct.put((int)hn,m);
            }
            if(distinct.size()<2)continue;
            double power=distinct.values().stream().mapToDouble(Match::powerFraction).sum();
            if(power>best+1e-12||Math.abs(power-best)<=1e-12&&(distinct.size()>selected.size()||distinct.size()==selected.size()&&f0>grid)){
                best=power;grid=f0;selected=List.copyOf(distinct.values());
            }
        }
        if(best<0)return new Result("NO_MULTI_PARTIAL_GRID",peaks.size(),total,null,0,0.,0.,0.,List.of());
        SpectralPartial strongest=peaks.stream().max(Comparator.comparingDouble(SpectralPartial::powerFraction)).orElseThrow();
        boolean included=selected.stream().anyMatch(m->m.frequencyHz()==strongest.frequencyHz()&&m.powerFraction()==strongest.powerFraction());
        double secondaryTotal=total-strongest.powerFraction();
        double secondaryMatched=best-(included?strongest.powerFraction():0);
        return new Result("EXPLORATORY_GRID_FIT",peaks.size(),total,grid,selected.size(),clamp(best/total),clamp(best),secondaryTotal>0?clamp(secondaryMatched/secondaryTotal):null,selected);
    }
    private static double clamp(double x){return Math.max(0,Math.min(1,x));}
}
