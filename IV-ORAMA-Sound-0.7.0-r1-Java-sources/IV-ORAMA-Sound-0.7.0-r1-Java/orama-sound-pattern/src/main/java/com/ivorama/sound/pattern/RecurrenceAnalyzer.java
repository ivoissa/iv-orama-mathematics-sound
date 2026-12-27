package com.ivorama.sound.pattern;
import com.ivorama.sound.core.Checks;
import java.util.Objects;

/** Delayed-vector recurrence descriptors, not a proof of deterministic chaos. */
public final class RecurrenceAnalyzer {
    private RecurrenceAnalyzer(){}
    public record Result(String status,int vectors,long eligiblePairs,long recurrentPairs,long diagonalLinePoints,Double recurrenceRate,Double diagonalFraction){}
    public static Result analyze(double[] values,int dimension,int lag,int theiler,double radius){
        Objects.requireNonNull(values);Checks.range("dimension",dimension,2,8);Checks.range("lag",lag,1,16);
        Checks.range("Theiler",theiler,0,100);Checks.positive("radius",radius);
        if(radius>1||values.length>2000)throw new IllegalArgumentException("invalid recurrence budget");
        double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY,scale=0;
        for(double v:values){Checks.finite("value",v);scale=Math.max(scale,Math.abs(v));min=Math.min(min,v);max=Math.max(max,v);}
        int n=Math.max(0,values.length-(dimension-1)*lag);
        if(n<=theiler+1)return new Result("INSUFFICIENT_VECTORS",n,0,0,0,null,null);
        if(max==min)return new Result("CONSTANT_SERIES",n,0,0,0,null,null);
        double lo=min/scale,range=max/scale-lo;
        if(range==0)return new Result("CONSTANT_AT_NUMERIC_SCALE",n,0,0,0,null,null);
        double[][] vectors=new double[n][dimension];
        for(int i=0;i<n;i++)for(int k=0;k<dimension;k++)vectors[i][k]=(values[i+k*lag]/scale-lo)/range;
        long eligible=0,recurrent=0,diagonal=0;double threshold=radius*radius*dimension;
        // Upper-triangle diagonal traversal: each unordered pair visited exactly once.
        for(int offset=theiler+1;offset<n;offset++){
            int run=0;
            for(int i=0;i+offset<n;i++){
                double distance=0;
                for(int k=0;k<dimension;k++){double delta=vectors[i][k]-vectors[i+offset][k];distance+=delta*delta;}
                eligible++;
                if(distance<=threshold){recurrent++;run++;}
                else {if(run>=2)diagonal+=run;run=0;}
            }
            if(run>=2)diagonal+=run;
        }
        return new Result("DESCRIPTIVE_RECURRENCE",n,eligible,recurrent,diagonal,recurrent/(double)eligible,recurrent==0?null:diagonal/(double)recurrent);
    }
}
