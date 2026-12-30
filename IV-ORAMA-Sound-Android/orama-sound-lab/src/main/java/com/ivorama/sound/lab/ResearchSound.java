package com.ivorama.sound.lab;

import com.ivorama.sound.spectral.Radix2Fft;
import com.ivorama.sound.experiment.Pcm16Wav;
import java.nio.file.Path;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;

/** Deterministic mathematical research models. No perceptual score is implied. */
public final class ResearchSound {
    private ResearchSound(){}
    public static final double TAU=2*Math.PI;
    private static void require(boolean condition,String message){if(!condition)throw new IllegalArgumentException(message);}
    private static boolean finite(double x){return Double.isFinite(x);}
    private static int length(int rate,double seconds){require(rate>=8000&&rate<=48000&&finite(seconds)&&seconds>=.01&&seconds<=60,"Durée ou taux hors limites");return (int)Math.round(rate*seconds);}
    private static void frequency(double hz,int rate){require(finite(hz)&&hz>0&&hz<rate/2.0,"Fréquence hors Nyquist");}
    public record Measures(double rms,double peak,double mean,double zeroCrossingsPerSecond){}
    public static Measures measure(double[] x,int rate){
        require(x.length>0&&rate>0,"Signal vide");double sum=0,sq=0,p=0;int z=0;
        for(int i=0;i<x.length;i++){double v=x[i];require(finite(v),"Échantillon non fini");sum+=v;sq+=v*v;p=Math.max(p,Math.abs(v));if(i>0&&(v>=0)!=(x[i-1]>=0))z++;}
        return new Measures(Math.sqrt(sq/x.length),p,sum/x.length,z*rate/(double)x.length);
    }
    public record Audio(double[] samples,int rate){}
    public static Audio excerpt(Path file,int channel,double start,double duration)throws IOException{
        var pcm=Pcm16Wav.read(file,LabImporter.MAX_BYTES);
        require(channel>=0&&channel<pcm.channels().length&&finite(start)&&start>=0&&finite(duration)&&duration>0&&duration<=60,"Extrait invalide");
        long a=Math.round(start*pcm.sampleRate());require(a<pcm.frames(),"Début après la fin");
        int n=(int)Math.min(pcm.frames()-a,Math.round(duration*pcm.sampleRate()));require(n>0,"Extrait vide");
        double[] x=new double[n];for(int i=0;i<n;i++)x[i]=pcm.channels()[channel][(int)a+i]/32768.0;return new Audio(x,pcm.sampleRate());
    }
    public record Block(double seconds,Measures measures){}
    public static Block[] blocks(double[] x,int rate,double seconds){
        require(finite(seconds)&&seconds>=.05&&seconds<=60&&rate>0&&x.length>0,"Bloc invalide");
        int n=(int)Math.max(1,Math.round(seconds*rate));Block[] out=new Block[(x.length+n-1)/n];
        for(int j=0;j<out.length;j++){int a=j*n;out[j]=new Block(a/(double)rate,measure(Arrays.copyOfRange(x,a,Math.min(x.length,a+n)),rate));}return out;
    }
    public record Spectrogram(double[][] db,int fft,int hop,int rate){}
    public static Spectrogram spectrogram(double[] x,int rate,int fft){
        require(rate>0&&x.length>0&&fft>=128&&fft<=8192&&(fft&(fft-1))==0,"STFT invalide");
        int hop=Math.max(fft/4,(int)Math.ceil(Math.max(0,x.length-fft)/239.0));
        int windows=1+(int)Math.ceil(Math.max(0,x.length-fft)/(double)hop);
        double[][] db=new double[windows][fft/2+1];double[] re=new double[fft],im=new double[fft];double gain=0;
        for(int i=0;i<fft;i++)gain+=.5-.5*Math.cos(TAU*i/fft);
        for(int t=0;t<windows;t++){Arrays.fill(im,0);for(int i=0;i<fft;i++){int j=t*hop+i;re[i]=j<x.length?x[j]*(.5-.5*Math.cos(TAU*i/fft)):0;}Radix2Fft.forward(re,im);
            for(int k=0;k<db[t].length;k++){double amplitude=Math.hypot(re[k],im[k])/gain*(k==0||k==fft/2?1:2);db[t][k]=20*Math.log10(Math.max(1e-8,amplitude));}}
        return new Spectrogram(db,fft,hop,rate);
    }
    /** Peak-preserving grouped STFT for bounded 3-D rendering. Each cell is max dBFS, not a mean. */
    public record EvolutionGrid(double[][] db,double[] seconds,double[] hz,double endSeconds,double endHz){}
    public static EvolutionGrid evolutionGrid(Spectrogram spectrogram,double limitHz,int maxRows,int maxColumns){
        require(finite(limitHz)&&limitHz>0&&maxRows>=2&&maxRows<=240&&maxColumns>=2&&maxColumns<=512,"Grille invalide");
        double[][] source=spectrogram.db();int frames=source.length,bins=Math.min(source[0].length,1+(int)Math.floor(Math.min(limitHz,spectrogram.rate()/2.0)*spectrogram.fft()/spectrogram.rate()));
        int rows=Math.min(frames,maxRows),cols=Math.min(bins,maxColumns);
        double[][] cells=new double[rows][cols];double[] time=new double[rows],hz=new double[cols];
        for(int t=0;t<rows;t++){
            int t0=t*frames/rows,t1=(t+1)*frames/rows;time[t]=(t0+t1-1)*.5*spectrogram.hop()/spectrogram.rate();
            for(int k=0;k<cols;k++){int k0=k*bins/cols,k1=(k+1)*bins/cols;double v=-160;
                for(int a=t0;a<t1;a++)for(int b=k0;b<k1;b++)v=Math.max(v,source[a][b]);cells[t][k]=v;
                hz[k]=(k0+k1-1)*.5*spectrogram.rate()/spectrogram.fft();
            }
        }
        return new EvolutionGrid(cells,time,hz,(frames-1)*spectrogram.hop()/(double)spectrogram.rate(),(bins-1)*spectrogram.rate()/(double)spectrogram.fft());
    }
    /** x''+2 gamma x'+omega^2 x=0, x(0)=x0 and x'(0)=v0. */
    public static double displacement(double hz,double gamma,double t,double x0,double v0){
        require(finite(hz)&&hz>0&&hz<=24000&&finite(gamma)&&gamma>=0&&gamma<=100000&&finite(t)&&t>=0&&finite(x0)&&finite(v0),"Oscillateur invalide");
        double w=TAU*hz,d=w*w-gamma*gamma,b=v0+gamma*x0;
        if(Math.abs(d)<1e-10*w*w)return Math.exp(-gamma*t)*(x0+b*t);
        if(d>0){double q=Math.sqrt(d);return Math.exp(-gamma*t)*(x0*Math.cos(q*t)+b*Math.sin(q*t)/q);}
        double q=Math.sqrt(-d),a=.5*(x0+b/q),c=.5*(x0-b/q);
        return a*Math.exp((-gamma+q)*t)+c*Math.exp((-gamma-q)*t);
    }
    public static double[] oscillator(int rate,double sec,double hz,double gamma){
        frequency(hz,rate);double[] x=new double[length(rate,sec)];for(int i=0;i<x.length;i++)x[i]=.5*displacement(hz,gamma,i/(double)rate,1,0);return x;
    }
    /** RK4 forced oscillator. Force chosen in acceleration units. Explicit stability bound. */
    public static double[] forced(int rate,double sec,double hz,double gamma,double drive,double force){
        frequency(hz,rate);frequency(drive,rate);require(finite(gamma)&&gamma>=0&&finite(force)&&TAU*hz/rate<=.5&&gamma/rate<=.2,"Pas RK4 trop grand / force invalide");
        double[] out=new double[length(rate,sec)];double dt=1.0/rate,w2=TAU*hz*TAU*hz,x=0,v=0;
        for(int i=0;i<out.length;i++){double t=i*dt;out[i]=x;
            double a=force*Math.sin(TAU*drive*t)-2*gamma*v-w2*x;
            double v2=v+a*dt/2,x2=x+v*dt/2,b=force*Math.sin(TAU*drive*(t+dt/2))-2*gamma*v2-w2*x2;
            double v3=v+b*dt/2,x3=x+v2*dt/2,c=force*Math.sin(TAU*drive*(t+dt/2))-2*gamma*v3-w2*x3;
            double v4=v+c*dt,x4=x+v3*dt,d=force*Math.sin(TAU*drive*(t+dt))-2*gamma*v4-w2*x4;
            x+=dt*(v+2*v2+2*v3+v4)/6;v+=dt*(a+2*b+2*c+d)/6;
        }return out;
    }
    public static double[] modal(int rate,double sec,double base,double gamma,double[] ratios,double[] weights){
        require(ratios.length>0&&ratios.length<=32&&ratios.length==weights.length,"Modes invalides");double sum=0;
        for(int j=0;j<ratios.length;j++){frequency(base*ratios[j],rate);require(finite(weights[j]),"Poids invalide");sum+=Math.abs(weights[j]);}
        require(sum>0,"Poids nuls");double[] out=new double[length(rate,sec)];
        for(int j=0;j<ratios.length;j++)for(int i=0;i<out.length;i++)out[i]+=.65*weights[j]/sum*displacement(base*ratios[j],gamma*(1+.15*j),i/(double)rate,1,0);return out;
    }
    public static double[] fm(int rate,double sec,double carrier,double modulator,double index){
        frequency(carrier,rate);frequency(modulator,rate);require(finite(index)&&index>=0&&index<=10&&carrier+(index+2)*modulator<rate/2.0,"FM hors bande approximative");
        double[] x=new double[length(rate,sec)];for(int i=0;i<x.length;i++){double t=i/(double)rate;x[i]=.5*Math.sin(TAU*carrier*t+index*Math.sin(TAU*modulator*t));}return x;
    }
    public static double[] convolve(double[] x,double[] h){
        require(x.length>0&&h.length>0&&(long)x.length*h.length<=20_000_000L,"Convolution trop coûteuse");double[] y=new double[x.length+h.length-1];
        for(int i=0;i<x.length;i++){require(finite(x[i]),"Signal invalide");for(int j=0;j<h.length;j++){require(finite(h[j]),"Impulsion invalide");y[i+j]+=x[i]*h[j];}}return y;
    }
    public static double[] echo(double[] x,int rate,double delay,double decay){
        require(x.length>0&&rate>0&&finite(delay)&&delay>=.01&&delay<=1&&finite(decay)&&Math.abs(decay)<=.9,"Écho invalide");
        int d=(int)Math.round(delay*rate);double[] y=Arrays.copyOf(x,x.length);for(int i=d;i<y.length;i++)y[i]+=decay*x[i-d];return y;
    }
    public record Fit(double damping,double gain,double cost,double initialCost){}
    /** Deterministic grid fit of decay and RMS, independently weighted relative errors. */
    public static Fit fit(int rate,double hz,double targetRms,double targetTail){
        frequency(hz,rate);require(finite(targetRms)&&targetRms>0&&targetRms<=.5&&finite(targetTail)&&targetTail>=0&&targetTail<=1,"Cibles invalides");
        double best=Double.POSITIVE_INFINITY,bd=0,bg=0,initial=0;
        for(int i=0;i<=30;i++){double gamma=i*.5;double[] x=oscillator(rate,1,hz,gamma);
            double rms=measure(x,rate).rms(),tail=measure(Arrays.copyOfRange(x,rate*3/4,rate),rate).rms()/rms;
            for(int j=1;j<=20;j++){double gain=j*.1,cost=Math.pow(gain*rms-targetRms,2)+.25*Math.pow(tail-targetTail,2);
                if(i==0&&j==10)initial=cost;if(cost<best){best=cost;bd=gamma;bg=gain;}}}
        return new Fit(bd,bg,best,initial);
    }
    public record Pitch(double hz,String note,double confidence){}
    private static String note(double hz){String[] names={"Do","Do#","Ré","Ré#","Mi","Fa","Fa#","Sol","Sol#","La","La#","Si"};int n=(int)Math.round(69+12*Math.log(hz/440)/Math.log(2));return names[Math.floorMod(n,12)]+(Math.floorDiv(n,12)-1);}
    public static Pitch pitch(double[] x,int rate){
        if(x.length<128||measure(x,rate).rms()<1e-5)return new Pitch(0,"Indéterminé",0);
        int n=Math.min(x.length,8192),min=Math.max(2,rate/1500),max=Math.min(n/2,rate/55);
        double[] s=Arrays.copyOf(x,n);double mean=measure(s,rate).mean();for(int i=0;i<n;i++)s[i]-=mean;
        double[] r=new double[max+1];for(int k=min;k<=max;k++){double a=0,b=0,c=0;for(int i=0;i<n-k;i++){a+=s[i]*s[i+k];b+=s[i]*s[i];c+=s[i+k]*s[i+k];}r[k]=b*c==0?0:a/Math.sqrt(b*c);}
        for(int k=min+1;k<max;k++)if(r[k]>=.85&&r[k]>=r[k-1]&&r[k]>r[k+1]){double f=rate/(double)k;return new Pitch(f,note(f),r[k]);}return new Pitch(0,"Indéterminé",0);
    }
    public record Tonality(String chord,String key,double chordMargin,double keyMargin){}
    /** Spectral pitch-class histogram. A chord/key suggestion, not a transcription. */
    public static Tonality tonality(double[] x,int rate){
        int fft=8192;var spec=spectrogram(x,rate,fft);double[] chroma=new double[12];
        for(double[] row:spec.db())for(int k=2;k<row.length-1;k++){
            double hz=k*rate/(double)fft;if(hz<55||hz>2000||row[k]<-55||row[k]<row[k-1]||row[k]<=row[k+1])continue;
            double offset=.5*(row[k-1]-row[k+1])/(row[k-1]-2*row[k]+row[k+1]);
            double refined=(k+offset)*rate/fft;int pc=Math.floorMod((int)Math.round(69+12*Math.log(refined/440)/Math.log(2)),12);
            chroma[pc]+=Math.pow(10,row[k]/10);
        }
        double total=Arrays.stream(chroma).sum();if(total<=1e-8)return new Tonality("Indéterminé","Indéterminée",0,0);
        int significant=0;for(int i=0;i<12;i++){chroma[i]/=total;if(chroma[i]>.06)significant++;}
        String[] names={"Do","Do#","Ré","Ré#","Mi","Fa","Fa#","Sol","Sol#","La","La#","Si"};
        double best=-1,second=-1,kbest=-1,ksecond=-1;String chord="",key="";
        for(int root=0;root<12;root++)for(int minor=0;minor<2;minor++){
            int third=minor==0?4:3;
            double a=chroma[root],b=chroma[(root+third)%12],c=chroma[(root+7)%12];double score=a+b+c+.5*Math.min(a,Math.min(b,c));
            if(score>best){second=best;best=score;chord=names[root]+(minor==0?" majeur":" mineur");}else second=Math.max(second,score);
            int[] scale=minor==0?new int[]{0,2,4,5,7,9,11}:new int[]{0,2,3,5,7,8,10};double ks=0;for(int step:scale)ks+=chroma[(root+step)%12];ks+=.15*a+.07*c;
            if(ks>kbest){ksecond=kbest;kbest=ks;key=names[root]+(minor==0?" majeur":" mineur");}else ksecond=Math.max(ksecond,ks);
        }
        return new Tonality(significant>=3&&best-second>.06?chord:"Indéterminé",significant>=5&&kbest-ksecond>.04?key:"Indéterminée",best-second,kbest-ksecond);
    }
    public record Tempo(double bpm,double confidence){}
    /** Envelope onset autocorrelation, 60–180 BPM; weak/ambiguous periodicity is rejected. */
    public static Tempo tempo(double[] x,int rate){
        int hop=Math.max(1,rate/100),n=x.length/hop;
        if(n<400)return new Tempo(0,0);
        double[] onset=new double[n];double prev=0;
        for(int j=0;j<n;j++){double sum=0;for(int i=0;i<hop;i++){double v=x[j*hop+i];sum+=v*v;}double rms=Math.sqrt(sum/hop);onset[j]=Math.max(0,rms-prev);prev=rms;}
        onset[0]=0;double energy=0;for(double a:onset)energy+=a*a;if(energy<1e-6)return new Tempo(0,0);
        double best=0;int lag=0;
        for(int k=33;k<=100;k++){double a=0,b=0,c=0;for(int j=0;j<n-k;j++){a+=onset[j]*onset[j+k];b+=onset[j]*onset[j];c+=onset[j+k]*onset[j+k];}double score=b*c>0?a/Math.sqrt(b*c):0;
            if(score>best+.015){best=score;lag=k;}}
        return best>=.5?new Tempo(60.0*rate/(hop*lag),best):new Tempo(0,best);
    }
    /** Original deterministic random walk, graph edges between adjacent scale degrees. */
    public static double[] walk(int rate,int steps,long seed,double base){
        require(steps>=1&&steps<=120,"Nombre de pas");frequency(base*2,rate);int[] semi={0,2,4,5,7,9,11,12};Random random=new Random(seed);double[] y=new double[length(rate,steps*.25)];int state=0,block=rate/4;
        for(int j=0;j<steps;j++){double f=base*Math.pow(2,semi[state]/12.0);for(int i=0;i<block&&j*block+i<y.length;i++){double env=Math.min(1,Math.min(i,block-1-i)/(rate*.012));y[j*block+i]=.35*env*Math.sin(TAU*f*i/rate);}int d=random.nextInt(3)-1;state=Math.max(0,Math.min(7,state+d));}return y;
    }
    /** Finite recursive motif, self-similar at each doubling, original notes. */
    public static double[] fractal(int rate,int depth,double base){
        require(depth>=0&&depth<=7,"Profondeur");frequency(base*2,rate);int count=1<<depth;double[] y=new double[length(rate,count*.125)];int block=rate/8;
        for(int j=0;j<count;j++){double f=base*Math.pow(2,Integer.bitCount(j)%5/12.0);for(int i=0;i<block;i++){double env=Math.min(1,Math.min(i,block-1-i)/(rate*.01));y[j*block+i]=.35*env*Math.sin(TAU*f*i/rate);}}return y;
    }
    /** Thin isotropic simply-supported rectangular plate; no claim to model free-edge plates. */
    public record Plate(double lx,double ly,double thickness,double young,double density,double poisson){
        public Plate{require(finite(lx)&&lx>0&&finite(ly)&&ly>0&&finite(thickness)&&thickness>0&&thickness<Math.min(lx,ly)/10&&finite(young)&&young>0&&finite(density)&&density>0&&finite(poisson)&&poisson>-.99&&poisson<.5,"Plaque invalide");}
        public double frequency(int m,int n){require(m>=1&&m<=64&&n>=1&&n<=64,"Mode invalide");double d=young*Math.pow(thickness,3)/(12*(1-poisson*poisson));return Math.PI/2*Math.sqrt(d/(density*thickness))*(Math.pow(m/lx,2)+Math.pow(n/ly,2));}
        public int[] nearest(double hz){require(finite(hz)&&hz>0,"Fréquence invalide");double err=Double.POSITIVE_INFINITY;int[] out={1,1};for(int m=1;m<=20;m++)for(int n=1;n<=20;n++){double e=Math.abs(frequency(m,n)-hz);if(e<err){err=e;out=new int[]{m,n};}}return out;}
        public double shape(int m,int n,double x,double y){frequency(m,n);require(x>=0&&x<=1&&y>=0&&y<=1,"Coordonnées normalisées");return Math.sin(Math.PI*m*x)*Math.sin(Math.PI*n*y);}
    }
    /** A swapped diagonal mode is the same basis vector, not an independent mode. */
    public static double visualizationMix(int m,int n,double mix){require(m>=1&&m<=64&&n>=1&&n<=64&&finite(mix)&&Math.abs(mix)<=1,"Mode ou mélange invalide");return m==n?0:mix;}
    public static double surface(Plate p,int m,int n,double x,double y,double mix){
        require(finite(mix)&&Math.abs(mix)<=1,"Mélange invalide");
        require(mix==0||Math.abs(p.lx()-p.ly())<1e-12,"Superposition dégénérée réservée à la plaque carrée");
        return (p.shape(m,n,x,y)+mix*p.shape(n,m,x,y))/(1+Math.abs(mix));
    }
}
