package com.ivorama.sound.entropy;
import com.ivorama.sound.core.Checks;

/** Discrete empirical entropy (bits); null for no observations. */
public final class ShannonEntropy {
    private ShannonEntropy(){}
    public record Result(long count,Double bits,Double normalized){}
    public static Result ofCounts(long[] counts){
        if(counts==null||counts.length<1||counts.length>1024)throw new IllegalArgumentException("invalid alphabet");
        long total=0;for(long c:counts){if(c<0)throw new IllegalArgumentException("negative count");total=Math.addExact(total,c);}
        if(total==0)return new Result(0,null,null);
        double h=0;
        for(long c:counts)if(c>0){double p=c/(double)total;h-=p*StrictMath.log(p)/StrictMath.log(2);}
        return new Result(total,h,counts.length==1?0:Math.min(1,h/(StrictMath.log(counts.length)/StrictMath.log(2))));
    }
    public static Result ofStates(int[] states,int alphabet){
        Checks.range("alphabet",alphabet,1,1024);long[] counts=new long[alphabet];
        for(int s:states){Checks.range("state",s,0,alphabet-1);counts[s]++;}
        return ofCounts(counts);
    }
}
