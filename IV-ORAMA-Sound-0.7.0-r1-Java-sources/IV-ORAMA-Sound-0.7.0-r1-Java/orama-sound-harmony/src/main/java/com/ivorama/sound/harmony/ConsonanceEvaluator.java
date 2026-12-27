package com.ivorama.sound.harmony;
import com.ivorama.sound.core.Checks;
import com.ivorama.sound.acoustics.FrequencyRatioCalculator;

/** Experimental rational-proximity proxy, NOT psychoacoustic consonance. */
public final class ConsonanceEvaluator {
    private ConsonanceEvaluator() {}
    public record Result(int numerator,int denominator,double signedErrorCents,double score) {}
    public static Result evaluate(double ratio,int maxTerm,double toleranceCents) {
        Checks.positive("ratio",ratio); Checks.range("max term",maxTerm,2,64);
        Checks.positive("tolerance cents",toleranceCents);
        if (ratio<1 || ratio>2) throw new IllegalArgumentException("ratio must be within [1,2]");
        Result best=null;
        for(int q=1;q<=maxTerm;q++) for(int p=q;p<=Math.min(maxTerm,2*q);p++) {
            if(gcd(p,q)!=1) continue;
            double error=FrequencyRatioCalculator.deviationCents(ratio,(double)p/q);
            double z=error/toleranceCents;
            double score=100*StrictMath.exp(-0.5*z*z)*3.0/(p+q+1.0);
            if(best==null || score>best.score()) best=new Result(p,q,error,score);
        }
        return best;
    }
    private static int gcd(int a,int b) { while(b!=0){int t=a%b;a=b;b=t;}return a; }
}
