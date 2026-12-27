package com.ivorama.sound.core;

/** Fixed reference sets and bounded random controls; not calibrated for perception. */
public record PatternConfig(int fibonacciMaxIndex,int primeBound,int controlTrials,long controlSeed,
                            int symmetryMaxBlocks,int zetaTerms) {
    public PatternConfig {
        Checks.range("fibonacciMaxIndex",fibonacciMaxIndex,2,40);
        Checks.range("primeBound",primeBound,3,997);
        Checks.range("controlTrials",controlTrials,100,2000);
        Checks.range("symmetryMaxBlocks",symmetryMaxBlocks,2,10000);
        Checks.range("zetaTerms",zetaTerms,1,1000000);
        if((long)controlTrials*symmetryMaxBlocks>10000000L)
            throw new IllegalArgumentException("symmetry control budget exceeds 10 million block-visits");
    }
    public static PatternConfig defaults(){return new PatternConfig(12,31,999,73,10000,10000);}
}
