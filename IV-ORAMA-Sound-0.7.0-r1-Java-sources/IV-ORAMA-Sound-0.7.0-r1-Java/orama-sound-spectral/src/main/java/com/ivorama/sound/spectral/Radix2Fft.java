package com.ivorama.sound.spectral;
import com.ivorama.sound.core.Checks;

/** In-place unnormalized forward DFT using radix-2 FFT. */
public final class Radix2Fft {
    private Radix2Fft() {}
    public static void forward(double[] re,double[] im) {
        if(re==null || im==null || re==im || re.length!=im.length || re.length<2 ||
           re.length>65536 || (re.length&(re.length-1))!=0) throw new IllegalArgumentException("FFT arrays");
        final int n=re.length;
        for(int i=0;i<n;i++) { Checks.finite("real",re[i]); Checks.finite("imaginary",im[i]); }
        for(int i=1,j=0;i<n;i++) {
            int bit=n>>>1;
            for(; (j&bit)!=0; bit>>>=1) j^=bit;
            j^=bit;
            if(i<j){double a=re[i];re[i]=re[j];re[j]=a;a=im[i];im[i]=im[j];im[j]=a;}
        }
        for(int len=2;len<=n;len<<=1) {
            double theta=-2*StrictMath.PI/len;
            double wr=StrictMath.cos(theta),wi=StrictMath.sin(theta);
            for(int i=0;i<n;i+=len) {
                double ur=1,ui=0;
                for(int j=0;j<len/2;j++) {
                    int a=i+j,b=a+len/2;
                    double tr=ur*re[b]-ui*im[b],ti=ur*im[b]+ui*re[b];
                    re[b]=re[a]-tr;im[b]=im[a]-ti;re[a]+=tr;im[a]+=ti;
                    double next=ur*wr-ui*wi;ui=ur*wi+ui*wr;ur=next;
                }
            }
        }
        for(int i=0;i<n;i++) {Checks.finite("FFT real",re[i]);Checks.finite("FFT imaginary",im[i]);}
    }
}
