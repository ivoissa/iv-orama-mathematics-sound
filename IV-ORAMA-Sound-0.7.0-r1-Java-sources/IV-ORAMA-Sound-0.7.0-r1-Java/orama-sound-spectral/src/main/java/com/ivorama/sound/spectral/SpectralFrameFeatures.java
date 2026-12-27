package com.ivorama.sound.spectral;
import com.ivorama.sound.core.Checks;

/** Descriptive feature vector from non-DC one-sided spectral powers. */
public final class SpectralFrameFeatures{
    private SpectralFrameFeatures(){}
    public record Result(double totalPower,Integer dominantBin,Double dominantHz,Double centroidHz,Double spreadHz,Double entropyNormalized,double[] probabilities){
        public Result{probabilities=probabilities.clone();}
        @Override public double[] probabilities(){return probabilities.clone();}
    }
    public static Result analyze(double[] power,double binHz){
        Checks.positive("binHz",binHz);if(binHz>192000)throw new IllegalArgumentException("bin width exceeds supported sample rate");
        if(power==null||power.length<3||power.length>32769)throw new IllegalArgumentException("spectral bin count");
        double sum=0;int dominant=1;double[] p=new double[power.length];
        for(int k=1;k<power.length;k++){Checks.nonNegative("power",power[k]);sum+=power[k];if(power[k]>power[dominant])dominant=k;}
        Checks.nonNegative("total power",sum);
        if(sum==0)return new Result(0,null,null,null,null,null,p);
        double centroid=0,entropy=0;
        for(int k=1;k<power.length;k++){p[k]=power[k]/sum;centroid+=k*binHz*p[k];if(p[k]>0)entropy-=p[k]*StrictMath.log(p[k]);}
        double variance=0;
        for(int k=1;k<power.length;k++){double delta=k*binHz-centroid;variance+=p[k]*delta*delta;}
        return new Result(sum,dominant,dominant*binHz,centroid,StrictMath.sqrt(variance),Math.max(0,Math.min(1,entropy/StrictMath.log(power.length-1))),p);
    }
    public static double flux(double[] previous,double[] current){
        if(previous==null||current==null||previous.length!=current.length||current.length<2)throw new IllegalArgumentException("unaligned probability arrays");
        double difference=0,s1=0,s2=0;
        for(int k=0;k<current.length;k++){
            Checks.nonNegative("previous probability",previous[k]);Checks.nonNegative("current probability",current[k]);
            difference+=Math.abs(previous[k]-current[k]);s1+=previous[k];s2+=current[k];
        }
        if(Math.abs(s1-1)>1e-8||Math.abs(s2-1)>1e-8)throw new IllegalArgumentException("probabilities must each sum to one");
        return Math.max(0,Math.min(1,difference/2));
    }
}
