package com.ivorama.sound.pattern;
import com.ivorama.sound.core.Checks;

/** Real Dirichlet series only, s>1. Not an acoustic indicator. */
public final class ZetaRealModel {
    private ZetaRealModel(){}
    public record Estimate(double s,int terms,double partialSum,double tailLower,double tailUpper){}
    public static Estimate estimate(double s,int terms){
        Checks.finite("s",s);if(s<=1||s>64)throw new IllegalArgumentException("s outside (1,64]");
        Checks.range("terms",terms,1,1000000);
        double sum=0,compensation=0;
        for(int n=1;n<=terms;n++){
            double y=StrictMath.pow(n,-s)-compensation;
            double next=sum+y;compensation=(next-sum)-y;sum=next;
        }
        double lower=StrictMath.pow(terms+1.0,1-s)/(s-1);
        double upper=StrictMath.pow(terms,1-s)/(s-1);
        return new Estimate(s,terms,sum,lower,upper);
    }
}
