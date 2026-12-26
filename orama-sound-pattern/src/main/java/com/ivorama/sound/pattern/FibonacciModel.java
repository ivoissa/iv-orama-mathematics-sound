package com.ivorama.sound.pattern;
import com.ivorama.sound.core.Checks;
import java.math.BigInteger;
import java.util.*;

public final class FibonacciModel {
    private FibonacciModel(){}
    /** Exact integer recurrence (0-based F0=0,F1=1). */
    public static BigInteger value(int index){
        Checks.range("index",index,0,4096);BigInteger a=BigInteger.ZERO,b=BigInteger.ONE;
        for(int i=0;i<index;i++){var next=a.add(b);a=b;b=next;}
        return a;
    }
    /** Ratios F(n+1)/F(n), n=2..maxIndex, in the fixed comparison octave. */
    public static List<Double> referenceRatios(int maxIndex){
        Checks.range("maxIndex",maxIndex,2,40);
        var ratios=new ArrayList<Double>();BigInteger a=BigInteger.ONE,b=BigInteger.TWO;
        for(int i=2;i<=maxIndex;i++){
            ratios.add(b.doubleValue()/a.doubleValue());var next=a.add(b);a=b;b=next;
        }
        return List.copyOf(ratios);
    }
}
