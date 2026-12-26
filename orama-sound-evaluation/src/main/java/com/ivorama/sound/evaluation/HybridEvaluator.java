package com.ivorama.sound.evaluation;

import java.util.Objects;

/** Explicit two-feature research composite, NOT a perceptual harmony or validated OSCI measure. */
public final class HybridEvaluator {
    private HybridEvaluator(){}
    private static void unit(String label,double v){
        if(!Double.isFinite(v)||v<0||v>1)throw new IllegalArgumentException(label+" must be in [0,1]");
    }
    private static void nullableUnit(String label,Double v){if(v!=null)unit(label,v);}
    public record Profile(double harmonicityWeight,double minimumCandidateCoverage,double minimumSecondaryPower){
        public Profile{
            unit("harmonicityWeight",harmonicityWeight);
            if(harmonicityWeight<=0||harmonicityWeight>=1)throw new IllegalArgumentException("both weights must be positive");
            unit("minimumCandidateCoverage",minimumCandidateCoverage);unit("minimumSecondaryPower",minimumSecondaryPower);
            if(minimumCandidateCoverage<=0||minimumSecondaryPower<=0)throw new IllegalArgumentException("coverage gates must be positive");
        }
        public double smoothnessWeight(){return 1-harmonicityWeight;}
        public static Profile defaults(){return new Profile(.5,.8,.01);}
    }
    /** Coverage and secondary power use the entire non-DC spectrum as denominator. */
    public record Input(double candidateCoverage,double secondaryPower,boolean zeroPadded,Double harmonicityOutsideDominant,Double roughness){
        public Input{
            unit("candidateCoverage",candidateCoverage);unit("secondaryPower",secondaryPower);
            if(secondaryPower>candidateCoverage)throw new IllegalArgumentException("secondary power exceeds coverage");
            nullableUnit("harmonicity",harmonicityOutsideDominant);nullableUnit("roughness",roughness);
            if(secondaryPower==0&&(harmonicityOutsideDominant!=null||roughness!=null))throw new IllegalArgumentException("no secondary peak power");
        }
    }
    public enum Status { AVAILABLE, NO_FULL_WINDOW, LOW_CANDIDATE_COVERAGE, LOW_SECONDARY_POWER, MISSING_FEATURE }
    public record Component(Double raw,Double oriented, double weight,Status status,Double weightedPoints){}
    public record Result(Profile profile,Input input,Component harmonicity,Component smoothness,double availableWeight,
                         Double experimentalComposite,Double minimumAcrossWeights,Double maximumAcrossWeights,
                         Double withoutHarmonicity,Double withoutSmoothness){}
    private static Component component(Double raw,boolean invert,double weight,Status gate){
        Double oriented=raw==null?null:invert?1-raw:raw;
        Status status=gate!=Status.AVAILABLE?gate:raw==null?Status.MISSING_FEATURE:Status.AVAILABLE;
        return new Component(raw,oriented,weight,status,status==Status.AVAILABLE?100*weight*oriented:null);
    }
    public static Result evaluate(Input input,Profile profile){
        Objects.requireNonNull(input);Objects.requireNonNull(profile);
        Status gate=input.zeroPadded()?Status.NO_FULL_WINDOW:
            input.candidateCoverage()<profile.minimumCandidateCoverage()?Status.LOW_CANDIDATE_COVERAGE:
            input.secondaryPower()<profile.minimumSecondaryPower()?Status.LOW_SECONDARY_POWER:Status.AVAILABLE;
        var h=component(input.harmonicityOutsideDominant(),false,profile.harmonicityWeight(),gate);
        var s=component(input.roughness(),true,profile.smoothnessWeight(),gate);
        double available=(h.status()==Status.AVAILABLE?h.weight():0)+(s.status()==Status.AVAILABLE?s.weight():0);
        if(h.status()!=Status.AVAILABLE||s.status()!=Status.AVAILABLE)
            return new Result(profile,input,h,s,available,null,null,null,null,null);
        double hp=100*h.oriented(),sp=100*s.oriented();
        // Full simplex endpoints = exact sensitivity bounds; leave-one-out renormalizes the retained component.
        return new Result(profile,input,h,s,available,h.weightedPoints()+s.weightedPoints(),Math.min(hp,sp),Math.max(hp,sp),sp,hp);
    }
    public enum Ordering { A_DOMINATES, B_DOMINATES, IDENTICAL, WEIGHT_DEPENDENT, NOT_COMPARABLE }
    public record Comparison(Ordering ordering,Double harmonicityWeightAtTie,Double differenceAtProfile){}
    /** Pairwise theoretical ranking over all possible convex weights, no inference about human preference. Caller must ensure identical upstream feature configurations. */
    public static Comparison compare(Result a,Result b){
        Objects.requireNonNull(a);Objects.requireNonNull(b);
        if(!a.profile().equals(b.profile())||a.experimentalComposite()==null||b.experimentalComposite()==null)
            return new Comparison(Ordering.NOT_COMPARABLE,null,null);
        double dh=a.harmonicity().oriented()-b.harmonicity().oriented(),ds=a.smoothness().oriented()-b.smoothness().oriented();
        double diff=a.experimentalComposite()-b.experimentalComposite();
        if(dh==0&&ds==0)return new Comparison(Ordering.IDENTICAL,null,diff);
        if(dh>=0&&ds>=0)return new Comparison(Ordering.A_DOMINATES,null,diff);
        if(dh<=0&&ds<=0)return new Comparison(Ordering.B_DOMINATES,null,diff);
        return new Comparison(Ordering.WEIGHT_DEPENDENT,-ds/(dh-ds),diff);
    }
}
