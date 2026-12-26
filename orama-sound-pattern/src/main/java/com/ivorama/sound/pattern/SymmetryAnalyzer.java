package com.ivorama.sound.pattern;
import com.ivorama.sound.core.Checks;
import java.util.*;

/** Mirror similarity of scalar block amplitudes; no claim about perceived symmetry. */
public final class SymmetryAnalyzer {
    private SymmetryAnalyzer(){}
    public static OptionalDouble mirrorScore(double[] values){
        if(values==null||values.length<2)throw new IllegalArgumentException("at least two blocks");
        double max=0;for(double v:values){Checks.nonNegative("block value",v);max=Math.max(max,v);}
        if(max==0)return OptionalDouble.empty();
        double error=0,total=0;
        for(int i=0;i<values.length/2;i++){
            double a=values[i]/max,b=values[values.length-1-i]/max;
            error+=Math.abs(a-b);total+=a+b;
        }
        // Unpaired middle block does not contribute to mirror comparisons.
        if(total==0)return OptionalDouble.empty();
        return OptionalDouble.of(Math.max(0,Math.min(1,1-error/total)));
    }
    public static double contrast(double[] values){
        if(values==null||values.length<2)throw new IllegalArgumentException("at least two blocks");
        double min=Double.POSITIVE_INFINITY,max=0;
        for(double v:values){Checks.nonNegative("block value",v);min=Math.min(min,v);max=Math.max(max,v);}
        return max==0?0:1-min/max;
    }
}
