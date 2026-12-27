package com.ivorama.sound.pattern;
import com.ivorama.sound.core.Checks;

/** Scalar mathematical reference. Never renders or returns an audio sequence. */
public final class LogisticMapStudy {
    private LogisticMapStudy(){}
    public record Result(double parameter,double initialState,int burnIn,int iterations,String status,Double lyapunovEstimate){}
    public static Result estimate(double r,double x,int burnIn,int count){
        Checks.positive("r",r);Checks.positive("x0",x);Checks.range("burnIn",burnIn,0,100000);Checks.range("iterations",count,10,1000000);
        if(r>4||x>=1)throw new IllegalArgumentException("outside logistic domain");
        double initial=x;for(int i=0;i<burnIn;i++)x=r*x*(1-x);
        double sum=0;
        for(int i=0;i<count;i++){
            double derivative=Math.abs(r*(1-2*x));
            if(derivative==0)return new Result(r,initial,burnIn,count,"ZERO_DERIVATIVE",null);
            sum+=StrictMath.log(derivative);
            x=r*x*(1-x);
        }
        return new Result(r,initial,burnIn,count,"FINITE_ITERATION_REFERENCE",sum/count);
    }
}
