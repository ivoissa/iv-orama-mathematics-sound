package com.ivorama.sound.spectral;

import java.util.*;

/** Invertible rectangular DFT of a real frame. Independent from the Hann analysis pipeline. */
public final class FourierFrame {
    public record Component(int bin,double hz,double amplitude,double phaseRadians) {}
    public record Edit(double gain,double phaseDegrees) {
        public Edit {
            if(!Double.isFinite(gain)||gain<0||gain>4||!Double.isFinite(phaseDegrees)||Math.abs(phaseDegrees)>360)
                throw new IllegalArgumentException("Gain 0–4, phase ±360°");
        }
    }
    private final double[] real,imag;
    private final int sampleRate,originalLength;
    public FourierFrame(double[] samples,int sampleRate,int fftSize) {
        if(samples==null||samples.length<1||samples.length>fftSize||sampleRate<8000||sampleRate>48000)
            throw new IllegalArgumentException("Fenêtre PCM ou fréquence invalide");
        if(fftSize<2||fftSize>65536||(fftSize&(fftSize-1))!=0)throw new IllegalArgumentException("Taille FFT");
        originalLength=samples.length;this.sampleRate=sampleRate;
        real=Arrays.copyOf(samples,fftSize);imag=new double[fftSize];
        Radix2Fft.forward(real,imag);
    }
    public int size(){return real.length;}
    public int length(){return originalLength;}
    public int sampleRate(){return sampleRate;}
    public double binHz(){return sampleRate/(double)size();}
    public Component component(int k){
        if(k<0||k>size()/2)throw new IllegalArgumentException("Indice FFT");
        boolean edge=k==0||k==size()/2;
        return new Component(k,k*binHz(), StrictMath.hypot(real[k],imag[k])*(edge?1:2)/size(),StrictMath.atan2(imag[k],real[k]));
    }
    public List<Component> strongest(int limit){
        if(limit<1||limit>64)throw new IllegalArgumentException("Nombre de composantes");
        List<Component> list=new ArrayList<>();
        for(int k=1;k<size()/2;k++)list.add(component(k));
        list.sort(Comparator.comparingDouble(Component::amplitude).reversed().thenComparingInt(Component::bin));
        return List.copyOf(list.subList(0,Math.min(limit,list.size())));
    }
    /** Exact real contribution of one interior coefficient, using the same edit as inverse FFT. */
    public double[] componentWave(int bin,Edit edit){
        checkInterior(bin);Objects.requireNonNull(edit);
        Component q=component(bin);double[] result=new double[originalLength];
        double phase=q.phaseRadians()+StrictMath.toRadians(edit.phaseDegrees());
        for(int i=0;i<result.length;i++)result[i]=q.amplitude()*edit.gain()*StrictMath.cos(2*StrictMath.PI*bin*i/size()+phase);
        return result;
    }
    /** Preserve conjugate symmetry. DC/Nyquist remain unchanged; a single bin can be isolated. */
    public double[] reconstruct(Map<Integer,Edit> edits,Integer isolate){
        Objects.requireNonNull(edits);
        if(isolate!=null)checkInterior(isolate);
        for(var e:edits.entrySet()){checkInterior(e.getKey());Objects.requireNonNull(e.getValue());}
        double[] r=new double[size()],i=new double[size()];
        if(isolate==null){r[0]=real[0];r[size()/2]=real[size()/2];}
        for(int k=1;k<size()/2;k++){
            if(isolate!=null&&isolate!=k)continue;
            Edit e=edits.get(k);
            double gain=e==null?1:e.gain(),theta=e==null?0:StrictMath.toRadians(e.phaseDegrees());
            double c=StrictMath.cos(theta),s=StrictMath.sin(theta);
            r[k]=gain*(real[k]*c-imag[k]*s);
            i[k]=gain*(real[k]*s+imag[k]*c);
            r[size()-k]=r[k];i[size()-k]=-i[k];
        }
        // IFFT(X) = conj(FFT(conj(X)))/N.
        for(int k=0;k<size();k++)i[k]=-i[k];
        Radix2Fft.forward(r,i);
        for(int k=0;k<size();k++)r[k]/=size();
        return Arrays.copyOf(r,originalLength);
    }
    /** Sine-window weighted overlap-add, hop N/2. Identity incl. boundaries if edits are empty.
     * Each edited bin affects the corresponding frequency band in every local window.
     */
    public static double[] reconstructSignal(double[] input,int sampleRate,int fftSize,Map<Integer,Edit> edits){
        if(input==null||input.length<1||sampleRate<8000||sampleRate>48000||input.length>sampleRate*60||fftSize<2||fftSize>65536||(fftSize&(fftSize-1))!=0)
            throw new IllegalArgumentException("Signal ou fenêtre hors limites");
        Objects.requireNonNull(edits);
        double[] out=new double[input.length],window=new double[fftSize];int hop=fftSize/2;
        for(int i=0;i<fftSize;i++)window[i]=StrictMath.sin(StrictMath.PI*(i+.5)/fftSize);
        for(int start=-hop;start<input.length;start+=hop){
            if(Thread.currentThread().isInterrupted())throw new java.util.concurrent.CancellationException();
            double[] frame=new double[fftSize];
            for(int i=0;i<fftSize;i++){int j=start+i;if(j>=0&&j<input.length)frame[i]=input[j]*window[i];}
            double[] reconstructed=new FourierFrame(frame,sampleRate,fftSize).reconstruct(edits,null);
            for(int i=0;i<fftSize;i++){int j=start+i;if(j>=0&&j<input.length)out[j]+=reconstructed[i]*window[i];}
        }
        // sin²(θ)+sin²(θ+π/2)=1, exactly two windows overlap at each sample.
        return out;
    }
    private void checkInterior(int k){if(k<=0||k>=size()/2)throw new IllegalArgumentException("Composante modifiable : 1 à N/2−1");}
}
