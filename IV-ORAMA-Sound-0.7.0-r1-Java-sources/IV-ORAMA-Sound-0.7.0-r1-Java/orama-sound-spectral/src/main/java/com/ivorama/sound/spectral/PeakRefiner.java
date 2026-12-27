package com.ivorama.sound.spectral;
import com.ivorama.sound.core.Checks;
import java.util.*;

/** Conservative peak candidates, not an instrument modal decomposition. */
public final class PeakRefiner {
    private PeakRefiner(){}
    public record Candidate(int bin,double binCenterHz,double estimatedHz,double offsetBins,
        boolean interpolated,double relativePeakPowerDb,double localPowerFraction){}
    public static List<Candidate> refine(double[] power,double binHz,int maxCount,double thresholdDb,int minSeparationBins) {
        if(power==null||power.length<5)throw new IllegalArgumentException("power spectrum too short");
        Checks.positive("bin width",binHz);Checks.range("maxCount",maxCount,1,32);
        Checks.finite("thresholdDb",thresholdDb);
        if(thresholdDb>0||thresholdDb< -120)throw new IllegalArgumentException("thresholdDb outside [-120,0]");
        Checks.range("separation",minSeparationBins,5,64);
        double total=0,max=0;
        for(int i=1;i<power.length;i++){
            Checks.nonNegative("power",power[i]);total+=power[i];
            if(i>=2&&i<power.length-1)max=Math.max(max,power[i]);
        }
        Checks.nonNegative("total",total);
        if(max==0||total==0)return List.of();
        double floor=max*StrictMath.pow(10,thresholdDb/10);
        var indices=new ArrayList<Integer>();
        for(int k=2;k<power.length-1;k++){
            if(power[k]>0&&power[k]>=floor&&power[k]>=power[k-1]&&power[k]>power[k+1])indices.add(k);
        }
        indices.sort(Comparator.<Integer>comparingDouble(k->power[k]).reversed().thenComparingInt(k->k));
        var selected=new ArrayList<Candidate>();
        for(int k:indices){
            if(selected.stream().anyMatch(c->Math.abs(c.bin()-k)<minSeparationBins))continue;
            double offset=0;boolean interpolated=false;
            if(power[k-1]>0&&power[k+1]>0){
                double l=StrictMath.log(power[k-1]),c=StrictMath.log(power[k]),r=StrictMath.log(power[k+1]);
                double denominator=l-2*c+r;
                if(denominator<0){
                    double estimate=0.5*(l-r)/denominator;
                    if(Double.isFinite(estimate)&&Math.abs(estimate)<=0.5){offset=estimate;interpolated=true;}
                }
            }
            double local=0;
            for(int j=Math.max(1,k-2);j<=Math.min(power.length-1,k+2);j++)local+=power[j];
            selected.add(new Candidate(k,k*binHz,(k+offset)*binHz,offset,interpolated,
                10*(StrictMath.log10(power[k])-StrictMath.log10(max)),local/total));
            if(selected.size()==maxCount)break;
        }
        return List.copyOf(selected);
    }
}
