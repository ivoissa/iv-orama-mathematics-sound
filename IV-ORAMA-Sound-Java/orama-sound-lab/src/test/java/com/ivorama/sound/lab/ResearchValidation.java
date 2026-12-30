package com.ivorama.sound.lab;
import java.nio.file.*;
import java.util.Arrays;

public final class ResearchValidation {
    static int count;
    static void check(String id,boolean ok){if(!ok)throw new AssertionError(id);count++;System.out.println("PASS "+id);}
    static boolean near(double a,double b,double e){return Math.abs(a-b)<=e;}
    static double[] tone(int rate,double hz,int n){double[] x=new double[n];for(int i=0;i<n;i++)x[i]=.5*Math.sin(2*Math.PI*hz*i/rate);return x;}
    public static void main(String[] args)throws Exception{
        int r=24000;double[] x=tone(r,375,r);var q=ResearchSound.measure(x,r);
        check("10-RMS analytique",near(q.rms(),.5/Math.sqrt(2),1e-12));
        check("10-peak",near(q.peak(),.5,1e-12));
        check("10-moyenne",near(q.mean(),0,1e-12));
        check("10-blocs",ResearchSound.blocks(x,r,.3).length==4);
        var s=ResearchSound.spectrogram(x,r,2048);int peak=0;for(int i=1;i<s.db()[0].length;i++)if(s.db()[0][i]>s.db()[0][peak])peak=i;
        check("10-STFT fréquence",peak==32);
        check("10-STFT amplitude",near(s.db()[0][peak],20*Math.log10(.5),1e-8));
        check("10-STFT silence",ResearchSound.spectrogram(new double[100],r,2048).db()[0][10]==-160);
        check("10-STFT bornée",ResearchSound.spectrogram(new double[r*60],r,512).db().length<=240);
        Path dir=Files.createTempDirectory("sound-test");Path wav=dir.resolve("a.wav");try{SoundWav.write(wav,r,x);var ex=ResearchSound.excerpt(wav,0,.25,.5);check("10-extrait",ex.samples().length==r/2&&near(ex.samples()[0],x[r/4],1.0/32768));}finally{Files.deleteIfExists(wav);Files.deleteIfExists(dir);}
        for(double g:new double[]{0,2,2*Math.PI*100,1000}){
            check("11-x0 gamma="+g,near(ResearchSound.displacement(100,g,0,.4,.3),.4,1e-12));
            check("11-v0 gamma="+g,near((ResearchSound.displacement(100,g,1e-8,.4,.3)-.4)/1e-8,.3,.002));
        }
        check("11-oscillation non amortie",near(ResearchSound.displacement(100,0,.005,1,0),-1,1e-12));
        check("11-amortissement",Math.abs(ResearchSound.displacement(100,4,3,1,0))<1e-4);
        check("11-modal",near(ResearchSound.modal(r,1,100,2,new double[]{1,2},new double[]{1,.5})[0],.65,1e-12));
        var forced=ResearchSound.forced(r,2,200,10,200,10000);
        check("12-force réponse non nulle",ResearchSound.measure(forced,r).rms()>0);
        check("12-force zéro",ResearchSound.measure(ResearchSound.forced(r,1,200,10,200,0),r).peak()==0);
        double expected=10000/(2*10*2*Math.PI*200);
        check("12-force régime permanent",near(ResearchSound.measure(Arrays.copyOfRange(forced,r,2*r),r).rms(),expected/Math.sqrt(2),.002));
        check("12-FM index nul",near(ResearchSound.measure(ResearchSound.fm(r,1,375,100,0),r).rms(),.5/Math.sqrt(2),1e-12));
        check("12-convolution analytique",Arrays.equals(ResearchSound.convolve(new double[]{1,2},new double[]{3,4}),new double[]{3,10,8}));
        check("12-écho retard",ResearchSound.echo(new double[1000],r,.02,.4)[999]==0);
        var f=ResearchSound.fit(r,250,.1,.2);
        check("13-fit amélioration",f.cost()<=f.initialCost()&&f.cost()<.01);
        check("13-fit déterministe",f.equals(ResearchSound.fit(r,250,.1,.2)));
        var p=ResearchSound.pitch(tone(r,440,r),r);
        check("14-note La4",p.note().equals("La4")&&near(p.hz(),440,6)&&p.confidence()>.9);
        check("14-note silence",ResearchSound.pitch(new double[2048],r).hz()==0);
        double[] chord=new double[r*2];for(double hz:new double[]{261.6256,329.6276,391.9954})for(int i=0;i<chord.length;i++)chord[i]+=.2*Math.sin(2*Math.PI*hz*i/r);
        check("14-accord Do majeur",ResearchSound.tonality(chord,r).chord().equals("Do majeur"));
        check("14-tonalité indéterminée sur silence",ResearchSound.tonality(new double[8192],r).key().equals("Indéterminée"));
        double[] ticks=new double[r*8];for(int i=0;i<ticks.length;i+=r/2)Arrays.fill(ticks,i,i+r/100,.5);
        check("14-tempo 120 BPM",near(ResearchSound.tempo(ticks,r).bpm(),120,2));
        check("14-tempo silence",ResearchSound.tempo(new double[r*5],r).bpm()==0);
        check("14-Markov seed",Arrays.equals(ResearchSound.walk(r,24,42,220),ResearchSound.walk(r,24,42,220)));
        check("14-Markov autre seed",!Arrays.equals(ResearchSound.walk(r,24,42,220),ResearchSound.walk(r,24,43,220)));
        check("15-fractale longueur",ResearchSound.fractal(r,5,220).length==r*4);
        check("15-fractale déterminisme",Arrays.equals(ResearchSound.fractal(r,5,220),ResearchSound.fractal(r,5,220)));
        var plate=new ResearchSound.Plate(.3,.3,.001,69e9,2700,.33);
        check("15-plaque dégénérescence",plate.frequency(2,3)==plate.frequency(3,2));
        check("15-plaque bord",Math.abs(plate.shape(3,2,1,.31))<1e-12);
        check("15-plaque noeud",Math.abs(plate.shape(2,1,.5,.5))<1e-12);
        check("15-plaque antinœud",near(plate.shape(1,1,.5,.5),1,1e-12));
        var thick=new ResearchSound.Plate(.3,.3,.002,69e9,2700,.33);
        check("15-plaque fréquence proportionnelle épaisseur",near(thick.frequency(2,3),2*plate.frequency(2,3),1e-9));
        check("15-plaque mode le plus proche",near(plate.frequency(plate.nearest(plate.frequency(2,3))[0],plate.nearest(plate.frequency(2,3))[1]),plate.frequency(2,3),1e-9));
        check("15-plaque antisymétrie",near(ResearchSound.surface(plate,2,3,.2,.4,-1),-ResearchSound.surface(plate,2,3,.4,.2,-1),1e-12));
        try{ResearchSound.fm(r,1,11000,1000,8);throw new AssertionError("FM invalide acceptée");}catch(IllegalArgumentException e){check("12-Nyquist limite",true);}
        var frame=new com.ivorama.sound.spectral.FourierFrame(tone(r,375,2048),r,2048);
        var edit=new com.ivorama.sound.spectral.FourierFrame.Edit(.7,37);
        double[] visual=frame.componentWave(32,edit),inverse=frame.reconstruct(java.util.Map.of(32,edit),32);
        double error=0;for(int i=0;i<visual.length;i++)error=Math.max(error,Math.abs(visual[i]-inverse[i]));
        check("15.1-composante graphique = IFFT isolée",error<1e-10);
        check("15.1-composante gain zéro",ResearchSound.measure(frame.componentWave(32,new com.ivorama.sound.spectral.FourierFrame.Edit(0,0)),r).peak()==0);
        check("15.1-reconstruction complète sinus",near(ResearchSound.measure(frame.reconstruct(java.util.Map.of(),null),r).rms(),.5/Math.sqrt(2),1e-10));
        double[] mixed=new double[2048];for(int i=0;i<mixed.length;i++)mixed[i]=.3*Math.cos(2*Math.PI*16*i/2048+.4)+.2*Math.cos(2*Math.PI*32*i/2048-.3)+.1*Math.cos(2*Math.PI*64*i/2048);
        var mf=new com.ivorama.sound.spectral.FourierFrame(mixed,r,2048);double[] sum=new double[mixed.length];
        for(int k:new int[]{16,32,64}){double[] wave=mf.componentWave(k,new com.ivorama.sound.spectral.FourierFrame.Edit(1,0));for(int i=0;i<sum.length;i++)sum[i]+=wave[i];}
        error=0;for(int i=0;i<sum.length;i++)error=Math.max(error,Math.abs(sum[i]-mixed[i]));
        check("15.1-fusion trois sinusoïdes",error<1e-10);
        check("15.1-mode diagonal mélange neutre",ResearchSound.visualizationMix(8,8,-.54)==0);
        check("15.1-mode distinct mélange conservé",ResearchSound.visualizationMix(3,8,-.54)==-.54);
        check("15.1-fréquence capture",near(plate.frequency(8,8),3453.63,.02));
        var grid=ResearchSound.evolutionGrid(s,2000,40,80);
        check("15.1-grille 3D bornée",grid.db().length<=40&&grid.db()[0].length<=80&&grid.endHz()<=2000);
        double maxGrid=-160;int maxBin=0;for(int k=0;k<grid.db()[0].length;k++)if(grid.db()[0][k]>maxGrid){maxGrid=grid.db()[0][k];maxBin=k;}
        check("15.1-grille 3D pic conservé",near(maxGrid,20*Math.log10(.5),1e-8)&&near(grid.hz()[maxBin],375,30));
        double[] change=new double[r*2];for(int i=0;i<change.length;i++)change[i]=.5*Math.sin(2*Math.PI*(i<r?375:750)*i/r);
        var moving=ResearchSound.evolutionGrid(ResearchSound.spectrogram(change,r,2048),2000,60,100);
        int startBin=0,endBin=0;double[] first=moving.db()[1],last=moving.db()[moving.db().length-2];
        for(int k=0;k<first.length;k++){if(first[k]>first[startBin])startBin=k;if(last[k]>last[endBin])endBin=k;}
        check("15.1-grille 3D évolution réelle 375 vers 750 Hz",near(moving.hz()[startBin],375,30)&&near(moving.hz()[endBin],750,30));
        var quiet=ResearchSound.evolutionGrid(ResearchSound.spectrogram(new double[r],r,2048),2000,40,80);
        check("15.1-grille 3D silence",quiet.db()[0][0]==-160);
        System.out.println("Research validation: "+count+" passed");
    }
}
