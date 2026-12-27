package com.ivorama.sound.pattern;
import com.ivorama.sound.core.Checks;
import java.util.*;

/** Permutation entropy with explicit exclusion of ties. */
public final class OrdinalPatternAnalyzer {
    private OrdinalPatternAnalyzer(){}
    public record Result(String status,int windows,int validWindows,int tiedWindows,Double bits,Double normalized){}
    private static int factorial(int n){int f=1;for(int i=2;i<=n;i++)f*=i;return f;}
    public static Result analyze(double[] values,int dimension,double tieTolerance){
        Objects.requireNonNull(values);Checks.range("dimension",dimension,2,6);Checks.nonNegative("tie tolerance",tieTolerance);
        if(tieTolerance>0.01||values.length>2000)throw new IllegalArgumentException("invalid ordinal budget");
        double max=0;for(double v:values){Checks.finite("value",v);max=Math.max(max,Math.abs(v));}
        int windows=Math.max(0,values.length-dimension+1),valid=0,tied=0;int[] counts=new int[factorial(dimension)];
        int[] ranks=new int[dimension];double scale=max==0?1:max;
        for(int start=0;start<windows;start++){
            for(int i=0;i<dimension;i++)ranks[i]=i;
            for(int i=1;i<dimension;i++){int v=ranks[i],j=i-1;while(j>=0&&values[start+ranks[j]]>values[start+v]){ranks[j+1]=ranks[j];j--;}ranks[j+1]=v;}
            boolean tie=false;
            for(int i=1;i<dimension;i++)if(Math.abs(values[start+ranks[i]]/scale-values[start+ranks[i-1]]/scale)<=tieTolerance){tie=true;break;}
            if(tie){tied++;continue;}
            int code=0;for(int i=0;i<dimension;i++){int smaller=0;for(int j=i+1;j<dimension;j++)if(ranks[j]<ranks[i])smaller++;code=code*(dimension-i)+smaller;}
            counts[code]++;valid++;
        }
        if(valid==0)return new Result(windows==0?"INSUFFICIENT_SAMPLES":"ALL_TIED",windows,0,tied,null,null);
        double bits=0;for(int count:counts)if(count>0){double p=count/(double)valid;bits-=p*StrictMath.log(p)/StrictMath.log(2);}
        return new Result("DESCRIPTIVE_ORDINAL_ENTROPY",windows,valid,tied,bits,Math.min(1,bits/(StrictMath.log(counts.length)/StrictMath.log(2))));
    }
}
