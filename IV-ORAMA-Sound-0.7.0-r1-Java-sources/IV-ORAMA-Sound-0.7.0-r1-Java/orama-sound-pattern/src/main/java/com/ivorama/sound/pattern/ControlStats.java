package com.ivorama.sound.pattern;
import java.util.Arrays;

/** Descriptive empirical control distribution, not a significance test. */
public record ControlStats(int validTrials,double mean,double q05,double q95,double tailFraction) {
    public static ControlStats summarize(double[] values,int count,double observed,boolean smallerIsCloser){
        if(count<1||count>values.length||!Double.isFinite(observed))throw new IllegalArgumentException("invalid controls");
        double[] a=Arrays.copyOf(values,count);double sum=0;int tail=0;
        for(double x:a){
            if(!Double.isFinite(x))throw new IllegalArgumentException("nonfinite control");
            sum+=x;
            // tolerance for floating-point ties, same in independent reference
            if(smallerIsCloser?x<=observed+1e-10:x>=observed-1e-10)tail++;
        }
        Arrays.sort(a);
        return new ControlStats(count,sum/count,a[(int)Math.floor((count-1)*.05)],a[(int)Math.floor((count-1)*.95)],(tail+1.0)/(count+1.0));
    }
}
