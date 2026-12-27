package com.ivorama.sound.entropy;
import java.util.*;

/** Empirical first-order transition matrix; unobserved rows are null, not invented self-loops. */
public final class MarkovChainEstimator {
    private MarkovChainEstimator(){}
    public record Result(long transitions,Double[][] probabilities,Double conditionalEntropyBits,
        Double conditionalEntropyNormalized,Double selfTransitionFraction){
        public Result{probabilities=copy(probabilities);}
        @Override public Double[][] probabilities(){return copy(probabilities);}
    }
    private static Double[][] copy(Double[][] m){return Arrays.stream(m).map(Double[]::clone).toArray(Double[][]::new);}
    public static Result estimate(TransitionGraph.Result graph){
        long[][] count=graph.transitions();int n=count.length;long total=graph.transitionCount(),self=0;
        Double[][] matrix=new Double[n][n];double conditional=0;
        for(int i=0;i<n;i++){
            long row=Arrays.stream(count[i]).sum();self+=count[i][i];
            if(row==0)continue;
            for(int j=0;j<n;j++)matrix[i][j]=count[i][j]/(double)row;
            conditional+=row/(double)total*ShannonEntropy.ofCounts(count[i]).bits();
        }
        return new Result(total,matrix,total==0?null:conditional,total==0?null:n==1?0:Math.min(1,conditional/(StrictMath.log(n)/StrictMath.log(2))),total==0?null:self/(double)total);
    }
}
