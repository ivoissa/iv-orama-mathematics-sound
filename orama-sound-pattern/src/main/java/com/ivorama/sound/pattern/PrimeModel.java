package com.ivorama.sound.pattern;
import com.ivorama.sound.core.Checks;
import java.util.*;

public final class PrimeModel {
    private PrimeModel(){}
    public static boolean isPrime(int n){
        if(n<2)return false;if(n%2==0)return n==2;
        for(int d=3;d<=n/d;d+=2)if(n%d==0)return false;return true;
    }
    public static List<Integer> primesUpTo(int bound){
        Checks.range("bound",bound,2,1000000);boolean[] composite=new boolean[bound+1];
        for(int p=2;p<=bound/p;p++)if(!composite[p])for(int j=p*p;j<=bound;j+=p)composite[j]=true;
        var primes=new ArrayList<Integer>();for(int p=2;p<=bound;p++)if(!composite[p])primes.add(p);
        return List.copyOf(primes);
    }
    /** Ratios p/q of distinct primes, both <= bound, within (1,2]. */
    public static List<Double> referenceRatios(int bound){
        Checks.range("prime ratio bound",bound,3,997);
        var primes=primesUpTo(bound);var ratios=new TreeSet<Double>();
        for(int q:primes)for(int p:primes)if(p>q&&p<=2*q)ratios.add((double)p/q);
        return List.copyOf(ratios);
    }
}
