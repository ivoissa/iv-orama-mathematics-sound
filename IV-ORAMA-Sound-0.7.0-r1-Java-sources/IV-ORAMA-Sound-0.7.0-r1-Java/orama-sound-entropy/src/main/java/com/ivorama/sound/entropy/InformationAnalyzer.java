package com.ivorama.sound.entropy;
import com.ivorama.sound.core.*;
import java.util.*;

/** Discrete RMS-level states, histogram-preserving order controls, no generated audio. */
public final class InformationAnalyzer {
    private InformationAnalyzer(){}
    public record Controls(int trials,double meanConditionalBits,double q05,double q95,double lowerTailFraction){}
    public record Result(String status,int blocks,int[] states,ShannonEntropy.Result marginal,TransitionGraph.Result graph,
        MarkovChainEstimator.Result markov,Controls controls){
        public Result{states=states.clone();}
        @Override public int[] states(){return states.clone();}
    }
    public static int state(double block,double peak,PerceptionInfoConfig cfg){
        Checks.nonNegative("block",block);Checks.positive("peak",peak);
        if(block>peak)throw new IllegalArgumentException("block exceeds peak");
        if(block==0)return 0;
        double db=20*(StrictMath.log10(block)-StrictMath.log10(peak));
        return db<cfg.lowDb()?0:db<cfg.mediumDb()?1:db<cfg.highDb()?2:3;
    }
    public static Result analyze(double[] rms,PerceptionInfoConfig cfg){
        Objects.requireNonNull(rms);Objects.requireNonNull(cfg);
        if(rms.length>cfg.maxInfoBlocks())return empty("BLOCK_BUDGET_EXCEEDED",rms.length);
        double peak=0;for(double v:rms){Checks.nonNegative("RMS",v);peak=Math.max(peak,v);}
        if(rms.length==0)return empty("NO_FULL_BLOCKS",0);
        if(peak==0)return empty("SILENCE",rms.length);
        int[] states=new int[rms.length];for(int i=0;i<rms.length;i++)states[i]=state(rms[i],peak,cfg);
        var marginal=ShannonEntropy.ofStates(states,4);var graph=TransitionGraph.analyze(states,4);var markov=MarkovChainEstimator.estimate(graph);
        String status=states.length<2?"INSUFFICIENT_TRANSITIONS":graph.visitedStates()<2?"CONSTANT_STATE":"DESCRIPTIVE_STATE_TRANSITIONS";
        Controls controls=null;
        if(status.equals("DESCRIPTIVE_STATE_TRANSITIONS")&&states.length>=4){
            var random=new Random(cfg.shuffleSeed());double[] values=new double[cfg.shuffleTrials()];int[] shuffled=states.clone();
            double sum=0;int tail=0;double observed=markov.conditionalEntropyBits();
            for(int t=0;t<values.length;t++){
                System.arraycopy(states,0,shuffled,0,states.length);
                for(int i=shuffled.length-1;i>0;i--){int j=random.nextInt(i+1);int v=shuffled[i];shuffled[i]=shuffled[j];shuffled[j]=v;}
                // identical histogram, only order changes; same empirical conditional estimator
                values[t]=MarkovChainEstimator.estimate(TransitionGraph.analyze(shuffled,4)).conditionalEntropyBits();
                sum+=values[t];if(values[t]<=observed+1e-10)tail++;
            }
            Arrays.sort(values);int n=values.length;
            controls=new Controls(n,sum/n,values[(int)Math.floor((n-1)*.05)],values[(int)Math.floor((n-1)*.95)],(tail+1.0)/(n+1.0));
        }
        return new Result(status,rms.length,states,marginal,graph,markov,controls);
    }
    private static Result empty(String status,int blocks){return new Result(status,blocks,new int[0],null,null,null,null);}
}
