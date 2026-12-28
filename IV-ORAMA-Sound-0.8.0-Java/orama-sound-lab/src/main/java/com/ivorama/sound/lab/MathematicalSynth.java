package com.ivorama.sound.lab;

import java.util.*;

/** Deterministic additive mathematical audio, no training or external service. */
public final class MathematicalSynth {
    public enum Family {
        HARMONIC("Harmoniques entières"), PYTHAGOREAN("Rapports pythagoriciens"),
        GOLDEN("Nombre d’or – puissances de φ"), FIBONACCI("Fibonacci – multiples entiers"),
        PRIME("Nombres premiers – multiples"), CUSTOM("Rapports personnalisés");
        private final String label;
        Family(String label){this.label=label;}
        public String label(){return label;}
    }
    public enum Envelope { CONSTANT, EXPONENTIAL }
    public record Partial(double ratio,double amplitude,double phaseDegrees){
        public Partial{
            require(ratio,.125,64,"rapport");require(amplitude,0,1,"amplitude");require(phaseDegrees,-360,360,"phase");
        }
    }
    public record Parameters(double baseHz,double durationSeconds,int sampleRate,double volume,
            Envelope envelope,double lambda,double attackSeconds,double releaseSeconds,
            double tremoloHz,double tremoloDepth,List<Partial> partials){
        public Parameters{
            require(baseHz,20,4000,"fréquence");require(durationSeconds,.2,10,"durée");
            if(sampleRate<8000||sampleRate>48000)throw new IllegalArgumentException("Échantillonnage");
            require(volume,0,.8,"volume");Objects.requireNonNull(envelope);require(lambda,0,20,"lambda");
            require(attackSeconds,0,2,"attaque");require(releaseSeconds,0,2,"relâchement");
            if(attackSeconds+releaseSeconds>durationSeconds)throw new IllegalArgumentException("Attaque + relâchement > durée");
            require(tremoloHz,0,20,"trémolo");require(tremoloDepth,0,1,"profondeur");
            partials=List.copyOf(partials);
            if(partials.isEmpty()||partials.size()>16)throw new IllegalArgumentException("1–16 composantes");
            for(Partial p:partials)if(baseHz*p.ratio()+(tremoloDepth>0?tremoloHz:0)>=sampleRate/2.0)throw new IllegalArgumentException("Une fréquence atteint Nyquist : diminuer la base ou les rapports");
        }
    }
    private MathematicalSynth(){}
    private static void require(double x,double min,double max,String label){
        if(!Double.isFinite(x)||x<min||x>max)throw new IllegalArgumentException(label+" : "+min+" à "+max);
    }
    public static List<Partial> family(Family f,int count,double falloff,double spread){
        if(count<1||count>8)throw new IllegalArgumentException("1–8 composantes prédéfinies");
        require(falloff,0,3,"pente");require(spread,-180,180,"phase");
        Objects.requireNonNull(f);
        double[] ratios=switch(f){
            case HARMONIC,CUSTOM->new double[]{1,2,3,4,5,6,7,8};
            case PYTHAGOREAN->new double[]{1,9.0/8,81.0/64,4.0/3,3.0/2,27.0/16,243.0/128,2};
            case GOLDEN->new double[]{1,phi(1),phi(2),phi(3),phi(4),phi(5),phi(6),phi(7)};
            case FIBONACCI->new double[]{1,2,3,5,8,13,21,34};
            case PRIME->new double[]{1,2,3,5,7,11,13,17};
        };
        List<Partial> out=new ArrayList<>();
        for(int i=0;i<count;i++)out.add(new Partial(ratios[i],StrictMath.pow(i+1,-falloff),((i*spread+180)%360+360)%360-180));
        return List.copyOf(out);
    }
    private static double phi(int n){return StrictMath.pow((1+StrictMath.sqrt(5))/2,n);}
    public static double[] render(Parameters p){
        int frames=(int)StrictMath.round(p.sampleRate()*p.durationSeconds());
        double[] out=new double[frames];double total=p.partials.stream().mapToDouble(Partial::amplitude).sum();
        if(total==0)return out;
        for(int i=0;i<frames;i++){
            // Keep the worker responsive to Android destruction.
            if((i&4095)==0&&Thread.currentThread().isInterrupted())throw new java.util.concurrent.CancellationException();
            double t=i/(double)p.sampleRate(),remaining=(frames-1-i)/(double)p.sampleRate();
            double a=p.attackSeconds()==0?1:Math.min(1,t/p.attackSeconds());
            double r=p.releaseSeconds()==0?1:Math.min(1,remaining/p.releaseSeconds());
            double env=a*r*(p.envelope()==Envelope.EXPONENTIAL?StrictMath.exp(-p.lambda()*t):1);
            // Tremolo only attenuates: 1-depth .. 1.
            double mod=1-p.tremoloDepth()*.5*(1-StrictMath.cos(2*StrictMath.PI*p.tremoloHz()*t));
            double sum=0;
            for(Partial part:p.partials())sum+=part.amplitude()*StrictMath.sin(2*StrictMath.PI*p.baseHz()*part.ratio()*t+StrictMath.toRadians(part.phaseDegrees()));
            out[i]=p.volume()*env*mod*sum/total;
        }
        return out;
    }
}
