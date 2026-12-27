package com.ivorama.sound.harmony;
import java.util.*;

/** Descriptive centroid and spread of selected nonoverlapping peak bands only. */
public final class SpectralBalanceAnalyzer {
    private SpectralBalanceAnalyzer(){}
    public record Result(double coverage,Double centroidHz,Double spreadHz){}
    public static Result analyze(List<SpectralPartial> peaks){
        double total=peaks.stream().mapToDouble(SpectralPartial::powerFraction).sum();
        if(total>1+1e-10)throw new IllegalArgumentException("invalid total power");
        if(total==0)return new Result(0,null,null);
        double mean=peaks.stream().mapToDouble(p->p.frequencyHz()*p.powerFraction()/total).sum();
        double variance=peaks.stream().mapToDouble(p->(p.frequencyHz()-mean)*(p.frequencyHz()-mean)*p.powerFraction()/total).sum();
        return new Result(total,mean,StrictMath.sqrt(variance));
    }
}
