package com.ivorama.sound.entropy;
import com.ivorama.sound.core.Checks;
import java.util.*;

/** Directed empirical adjacency graph. No invented edges for unobserved transitions. */
public final class TransitionGraph {
    private TransitionGraph(){}
    public record Result(long[] visitCounts,long[][] transitions,long transitionCount,int visitedStates,
        int directedEdges,int selfLoops,int stronglyConnectedComponents,Double visitedDensity,Double reachableOrderedFraction){
        public Result{visitCounts=visitCounts.clone();transitions=copy(transitions);}
        @Override public long[] visitCounts(){return visitCounts.clone();}
        @Override public long[][] transitions(){return copy(transitions);}
    }
    private static long[][] copy(long[][] m){return Arrays.stream(m).map(long[]::clone).toArray(long[][]::new);}
    public static Result analyze(int[] states,int alphabet){
        Checks.range("alphabet",alphabet,1,64);
        long[] visits=new long[alphabet];long[][] count=new long[alphabet][alphabet];
        for(int i=0;i<states.length;i++){
            int state=Checks.range("state",states[i],0,alphabet-1);visits[state]++;
            if(i>0)count[states[i-1]][state]++;
        }
        int visited=0,edges=0,self=0;boolean[][] reach=new boolean[alphabet][alphabet];
        for(int i=0;i<alphabet;i++){
            if(visits[i]>0){visited++;reach[i][i]=true;}
            for(int j=0;j<alphabet;j++)if(count[i][j]>0){reach[i][j]=true;edges++;if(i==j)self++;}
        }
        for(int k=0;k<alphabet;k++)for(int i=0;i<alphabet;i++)for(int j=0;j<alphabet;j++)
            reach[i][j]|=reach[i][k]&&reach[k][j];
        boolean[] assigned=new boolean[alphabet];int scc=0,ordered=0;
        for(int i=0;i<alphabet;i++)if(visits[i]>0){
            if(!assigned[i]){scc++;for(int j=0;j<alphabet;j++)if(reach[i][j]&&reach[j][i])assigned[j]=true;}
            for(int j=0;j<alphabet;j++)if(i!=j&&reach[i][j])ordered++;
        }
        return new Result(visits,count,Math.max(0,states.length-1L),visited,edges,self,scc,
            visited==0?null:edges/(double)(visited*visited),visited<2?null:ordered/(double)(visited*(visited-1)));
    }
}
