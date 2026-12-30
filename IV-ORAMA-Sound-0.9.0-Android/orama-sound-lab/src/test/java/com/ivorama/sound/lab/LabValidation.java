package com.ivorama.sound.lab;
import com.ivorama.sound.lab.BlindTrial.*;
import com.ivorama.sound.spectral.FourierFrame;
import com.ivorama.sound.experiment.Pcm16Wav;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class LabValidation {
    private LabValidation(){}
    @FunctionalInterface interface Test {void run()throws Exception;}
    public record Case(String name,Test test){}
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    private static void reject(Class<? extends Throwable> expected,Test t)throws Exception{
        try{t.run();}catch(Throwable e){if(expected.isInstance(e))return;throw new AssertionError(e);}throw new AssertionError("Expected "+expected);
    }
    private static Path root(){
        Path p=Path.of("").toAbsolutePath();while(p!=null&&!Files.exists(p.resolve("data/reference/ORAMA-Bol-Tibetain-Frappe-IA.wav")))p=p.getParent();
        return Objects.requireNonNull(p);
    }
    private static Path fixture(String kind){return root().resolve("data/reference/ORAMA-Bol-Tibetain-"+kind+"-IA.wav");}
    private static Path temp;
    private static LabClip a,b;
    private static synchronized void load()throws Exception{
        if(a!=null&&b!=null)return;
        temp=Files.createTempDirectory("orama-lab-tests-");
        try(var in=Files.newInputStream(fixture("Frappe"))){a=LabImporter.load(in,temp,"bol A");}
        try(var in=Files.newInputStream(fixture("Continu"))){b=LabImporter.load(in,temp,"bol B");}
    }
    private static BlindTrial trial()throws Exception{load();return new BlindTrial(a,b,new Random(42));}
    private static Ratings ratings(){return new Ratings(5,6,null,3,7);}
    private static void finishPlayback(BlindTrial t){t.markCompleted(Side.A);t.markCompleted(Side.B);}
    private static long count(Path dir)throws IOException{try(var files=Files.list(dir)){return files.count();}}
    public static List<Case> cases(){return List.of(
        new Case("lab.wav.import-exact-bytes",()->{load();check(Files.mismatch(a.file(),fixture("Frappe"))==-1);check(Files.mismatch(b.file(),fixture("Continu"))==-1);}),
        new Case("lab.wav.actual-analysis",()->{load();check(a.report().sampleRate()==48000&&b.report().channels()==2&&a.report().hybrid().result().experimentalComposite()!=null&&b.report().hybrid().result().experimentalComposite()==null);}),
        new Case("lab.wav.distinct-hashes",()->{load();check(!a.report().sha256().equals(b.report().sha256()));}),
        new Case("lab.wav.invalid-no-leak",()->{load();long before=count(temp);reject(IOException.class,()->LabImporter.load(new ByteArrayInputStream(new byte[50]),temp,"bad"));check(count(temp)==before);}),
        new Case("lab.wav.null-source",()->{load();reject(IOException.class,()->LabImporter.load(null,temp,"bad"));}),
        new Case("lab.wav.size-budget",()->{load();long before=count(temp);InputStream tooBig=new InputStream(){long remaining=LabImporter.MAX_BYTES+1;public int read(){return remaining-->0?0:-1;}public int read(byte[] b,int off,int len){if(remaining<=0)return -1;int n=(int)Math.min(remaining,len);remaining-=n;return n;}};reject(IOException.class,()->LabImporter.load(tooBig,temp,"large"));check(count(temp)==before);}),
        new Case("lab.wav.cancel-cleanup",()->{load();long before=count(temp);try{Thread.currentThread().interrupt();reject(InterruptedIOException.class,()->LabImporter.load(new ByteArrayInputStream(new byte[100]),temp,"cancel"));}finally{Thread.interrupted();}check(count(temp)==before);}),
        new Case("lab.blind.same-hash-refused",()->{load();reject(IllegalArgumentException.class,()->new BlindTrial(a,a,new Random(1)));}),
        new Case("lab.blind.random-mapping",()->{load();var t1=new BlindTrial(a,b,new Random(){private static final long serialVersionUID=1;public boolean nextBoolean(){return false;}});var t2=new BlindTrial(a,b,new Random(){private static final long serialVersionUID=1;public boolean nextBoolean(){return true;}});check(t1.playbackFile(Side.A).equals(a.file())&&t2.playbackFile(Side.A).equals(b.file()));}),
        new Case("lab.blind.no-reveal",()->{var t=trial();reject(IllegalStateException.class,()->t.reveal(Side.A));}),
        new Case("lab.blind.no-vote-before-listening",()->{var t=trial();reject(IllegalStateException.class,()->t.finish(temp,ratings(),ratings(),Preference.A));}),
        new Case("lab.blind.one-side-not-enough",()->{var t=trial();t.markCompleted(Side.A);t.markCompleted(Side.A);check(!t.ready());}),
        new Case("lab.blind.both-sides",()->{var t=trial();finishPlayback(t);check(t.ready()&&t.played(Side.A)&&t.played(Side.B));}),
        new Case("lab.blind.rating-boundaries",()->{new Ratings(1,7,null,1,7);reject(IllegalArgumentException.class,()->new Ratings(0,null,null,null,null));reject(IllegalArgumentException.class,()->new Ratings(null,8,null,null,null));}),
        new Case("lab.blind.save-and-reveal",()->{var t=trial();t.markCompleted(Side.B);t.markCompleted(Side.A);var path=t.finish(temp,ratings(),new Ratings(null,null,null,null,null),Preference.UNDETERMINED);check(t.closed()&&!t.ready());check(t.reveal(Side.A).file().equals(t.playbackFile(Side.A)));var lines=Files.readAllLines(path);check(lines.size()==3&&lines.get(1).contains("B|A,5,6,,3,7,UNDETERMINED")&&lines.get(2).contains("B|A,,,,,,UNDETERMINED")&&lines.get(1).contains(t.reveal(Side.A).report().sha256()));check(lines.get(0).split(",",-1).length==lines.get(1).split(",",-1).length&&lines.get(0).split(",",-1).length==lines.get(2).split(",",-1).length);check(!lines.get(1).contains("bol A")&&!lines.get(1).contains("bol B"));}),
        new Case("lab.blind.no-double-vote",()->{var t=trial();finishPlayback(t);t.finish(temp,ratings(),ratings(),Preference.EQUAL);reject(IllegalStateException.class,()->t.finish(temp,ratings(),ratings(),Preference.A));reject(IllegalStateException.class,()->t.markCompleted(Side.A));}),
        new Case("lab.blind.failed-save-not-revealed",()->{var t=trial();finishPlayback(t);Path file=Files.createTempFile(temp,"notdir",".tmp");reject(IOException.class,()->t.finish(file,ratings(),ratings(),Preference.B));check(t.ready());reject(IllegalStateException.class,()->t.reveal(Side.B));}),
        new Case("lab.controls.same-default",()->{load();check(Math.abs(LabControls.reweight(a.report(),50).experimentalComposite()-a.report().hybrid().result().experimentalComposite())<1e-12);}),
        new Case("lab.controls.weight-not-sound",()->{load();var before=a.report().sha256();var r=LabControls.reweight(a.report(),95);check(r.experimentalComposite()<LabControls.reweight(a.report(),5).experimentalComposite());check(a.report().sha256().equals(before)&&Files.mismatch(a.file(),fixture("Frappe"))==-1);}),
        new Case("lab.controls.missing-stays-missing",()->{load();check(LabControls.reweight(b.report(),5).experimentalComposite()==null);}),
        new Case("lab.controls.invalid-range",()->{load();reject(IllegalArgumentException.class,()->LabControls.reweight(a.report(),0));reject(IllegalArgumentException.class,()->LabControls.reweight(a.report(),100));}),
        new Case("mp3.pcm-stereo-endianness",()->{load();var sink=new Pcm16Sink(8000,2);sink.append(java.nio.ByteBuffer.wrap(new byte[]{1,0,-1,-1,0,1,0,-128}),java.nio.ByteOrder.LITTLE_ENDIAN);sink.append(java.nio.ByteBuffer.wrap(new byte[]{0,2,-128,0}),java.nio.ByteOrder.BIG_ENDIAN);Path output=temp.resolve("stereo-import.wav");sink.writeWav(output);var pcm=Pcm16Wav.read(output,1024);check(pcm.frames()==3&&pcm.channels().length==2&&pcm.channels()[0][0]==1&&pcm.channels()[1][0]==-1&&pcm.channels()[0][1]==256&&pcm.channels()[1][1]==Short.MIN_VALUE&&pcm.channels()[0][2]==2&&pcm.channels()[1][2]==Short.MIN_VALUE);}),
        new Case("mp3.pcm-duration-cap",()->{var sink=new Pcm16Sink(8000,2);sink.append(java.nio.ByteBuffer.allocate(8000*60*4),java.nio.ByteOrder.LITTLE_ENDIAN);check(!sink.truncated()&&sink.frames()==480000);sink.append(java.nio.ByteBuffer.allocate(4),java.nio.ByteOrder.LITTLE_ENDIAN);check(sink.truncated()&&sink.frames()==480000);}),
        new Case("mp3.pcm-invalid",()->{reject(IOException.class,()->new Pcm16Sink(96000,2));reject(IOException.class,()->new Pcm16Sink(8000,3));var sink=new Pcm16Sink(8000,2);reject(IOException.class,()->sink.append(java.nio.ByteBuffer.allocate(3),java.nio.ByteOrder.LITTLE_ENDIAN));load();reject(IOException.class,()->sink.writeWav(temp.resolve("empty.wav")));}),
        new Case("mp3.routing-wave-pass-through",()->{load();try(var in=Files.newInputStream(fixture("Frappe"))){var c=AudioImport.load(in,temp,"test.wav",(x,y,z)->{throw new AssertionError("WAV routed to decoder");},LabClip.Decoder.ANDROID_MEDIACODEC,()->false);try{check(c.inputAudio()==null&&Files.mismatch(c.file(),fixture("Frappe"))==-1&&c.analysisJson().equals(c.report().toJson()));}finally{Files.deleteIfExists(c.file());}}}),
        new Case("mp3.routing-content-provenance",()->{load();byte[] original={2,4,6,8};long before=count(temp);var c=AudioImport.load(new ByteArrayInputStream(original),temp,"test.wav",(x,y,z)->{check(Arrays.equals(Files.readAllBytes(x),original));Files.copy(fixture("Continu"),y);return true;},LabClip.Decoder.ANDROID_MEDIACODEC,()->false);try{check(c.inputAudio()!=null&&c.inputAudio().truncated()&&c.inputAudio().originalSha256().equals("02d0e6c850c1f217b93796418d5e794da433d2c3bdbf32b88565f12e33bcfd62"));check(c.analysisJson().contains("\"inputAudio\"")&&c.analysisJson().contains("\"truncatedToFirst60DecodedSeconds\":true")&&c.report().sha256().equals(b.report().sha256()));check(count(temp)==before+1);}finally{Files.deleteIfExists(c.file());}check(count(temp)==before);}),
        new Case("mp3.failed-decode-cleanup",()->{load();long before=count(temp);reject(IOException.class,()->AudioImport.load(new ByteArrayInputStream(new byte[]{1,2}),temp,"bad",(x,y,z)->{Files.write(y,new byte[]{1});throw new IOException("invalid");},LabClip.Decoder.ANDROID_MEDIACODEC,()->false));check(count(temp)==before);}),
        new Case("mp3.cancel-cleanup",()->{load();long before=count(temp);reject(InterruptedIOException.class,()->AudioImport.load(new ByteArrayInputStream(new byte[]{1,2}),temp,"cancel",(x,y,z)->{throw new AssertionError("Cancelled decoder called");},LabClip.Decoder.ANDROID_MEDIACODEC,()->true));check(count(temp)==before);}),
        new Case("fourier.roundtrip",()->{double[] x=new double[1024];Random rng=new Random(31);for(int i=0;i<x.length;i++)x[i]=rng.nextDouble()-.5;var f=new FourierFrame(x,48000,1024);near(x,f.reconstruct(Map.of(),null),1e-10);}),
        new Case("fourier.padding",()->{double[] x={.2,-.4,.6,.1,.3};near(x,new FourierFrame(x,8000,8).reconstruct(Map.of(),null),1e-12);}),
        new Case("fourier.dc-nyquist",()->{double[] x=new double[64];for(int i=0;i<x.length;i++)x[i]=.1+(i%2==0?.2:-.2);var f=new FourierFrame(x,8000,64);near(x,f.reconstruct(Map.of(),null),1e-12);check(Math.abs(f.component(0).amplitude()-.1)<1e-12);check(Math.abs(f.component(32).amplitude()-.2)<1e-12);}),
        new Case("fourier.amplitude-phase",()->{int n=256;double[] x=new double[n],expected=new double[n];for(int i=0;i<n;i++){double t=2*Math.PI*7*i/n;x[i]=.3*Math.cos(t);expected[i]=.6*Math.cos(t+Math.PI/2);}var f=new FourierFrame(x,8000,n);check(Math.abs(f.component(7).amplitude()-.3)<1e-12);near(expected,f.reconstruct(Map.of(7,new FourierFrame.Edit(2,90)),null),1e-11);}),
        new Case("fourier.isolate",()->{int n=256;double[] x=new double[n],iso=new double[n];for(int i=0;i<n;i++){iso[i]=.2*Math.sin(2*Math.PI*3*i/n);x[i]=iso[i]+.5*Math.cos(2*Math.PI*11*i/n)+.1;}var f=new FourierFrame(x,8000,n);near(iso,f.reconstruct(Map.of(),3),1e-11);check(f.strongest(2).get(0).bin()==11);near(iso,f.reconstruct(Map.of(11,new FourierFrame.Edit(0,0)),3),1e-11);}),
        new Case("fourier.full-overlap-add",()->{double[] x=new double[12345];Random rng=new Random(31);for(int i=0;i<x.length;i++)x[i]=rng.nextDouble()-.5;near(x,FourierFrame.reconstructSignal(x,8000,1024,Map.of()),1e-10);}),
        new Case("fourier.full-short",()->{double[] x={.2,-.4,.6,.1,.3};near(x,FourierFrame.reconstructSignal(x,8000,1024,Map.of()),1e-10);}),
        new Case("fourier.full-zero",()->{double[] x=new double[4096];near(x,FourierFrame.reconstructSignal(x,8000,1024,Map.of(4,new FourierFrame.Edit(4,90))),0);}),
        new Case("fourier.invalid",()->{reject(IllegalArgumentException.class,()->new FourierFrame(new double[1],8000,3));var f=new FourierFrame(new double[8],8000,8);reject(IllegalArgumentException.class,()->f.reconstruct(Map.of(0,new FourierFrame.Edit(1,0)),null));reject(IllegalArgumentException.class,()->new FourierFrame.Edit(Double.NaN,0));}),
        new Case("synth.families",()->{for(var family:MathematicalSynth.Family.values()){var p=MathematicalSynth.family(family,5,1,30);check(p.size()==5&&p.get(0).ratio()==1&&p.get(0).amplitude()==1);for(var component:p)check(component.amplitude()>=0&&component.ratio()>=1);}check(Math.abs(MathematicalSynth.family(MathematicalSynth.Family.GOLDEN,2,1,0).get(1).ratio()-(1+Math.sqrt(5))/2)<1e-12);}),
        new Case("synth.deterministic",()->{var p=parameters(List.of(new MathematicalSynth.Partial(1,1,0)),MathematicalSynth.Envelope.CONSTANT,0);double[] x=MathematicalSynth.render(p);near(x,MathematicalSynth.render(p),0);check(x.length==8000);for(int i=0;i<x.length;i++)check(Math.abs(x[i]-.5*Math.sin(2*Math.PI*250*i/8000))<1e-11);}),
        new Case("synth.exponential",()->{var p=parameters(List.of(new MathematicalSynth.Partial(1,1,90)),MathematicalSynth.Envelope.EXPONENTIAL,2);double[] x=MathematicalSynth.render(p);check(Math.abs(x[0]-.5)<1e-12);check(Math.abs(x[4000]-.5*Math.exp(-1))<1e-11);}),
        new Case("synth.silence",()->{double[] x=MathematicalSynth.render(parameters(List.of(new MathematicalSynth.Partial(1,0,0)),MathematicalSynth.Envelope.CONSTANT,0));for(double v:x)check(v==0);}),
        new Case("synth.nyquist",()->reject(IllegalArgumentException.class,()->parameters(List.of(new MathematicalSynth.Partial(16,1,0)),MathematicalSynth.Envelope.CONSTANT,0))),
        new Case("synth.attack-release-tremolo",()->{var p=new MathematicalSynth.Parameters(250,1,8000,.5,MathematicalSynth.Envelope.CONSTANT,0,.1,.1,2,.8,List.of(new MathematicalSynth.Partial(1,1,90)));double[] x=MathematicalSynth.render(p);check(x[0]==0&&x[x.length-1]==0);check(Math.abs(x[2000]+.1)<1e-10);for(double v:x)check(Math.abs(v)<=.50000001);}),
        new Case("wav.pcm-exact",()->{load();Path path=temp.resolve("roundtrip.wav");double[] x={-1,-.5,0,.5,32767/32768.0};check(SoundWav.write(path,8000,x)==1);var y=Pcm16Wav.read(path,1024);for(int i=0;i<x.length;i++)check(y.channels()[0][i]/32768.0==x[i]);reject(FileAlreadyExistsException.class,()->SoundWav.write(path,8000,x));}),
        new Case("wav.overload",()->{load();Path path=temp.resolve("overload.wav");double gain=SoundWav.write(path,8000,new double[]{2,-2});check(Math.abs(gain-.475)<1e-12);check(Math.abs(Pcm16Wav.read(path,100).channels()[0][0]/32768.0-.95)<1e-4);}),
        new Case("wav.preview",()->{double[] p=SoundWav.preview(new double[]{.01,-.01},8000);check(p.length==16000&&p[0]==0&&p[p.length-1]==0&&Math.abs(p[800])==.4);}),
        new Case("wav.real-frame",()->{load();var slice=SoundWav.extract(b.file(),1,.55,16384);var raw=Pcm16Wav.read(b.file(),LabImporter.MAX_BYTES);double[] got=slice.frame().reconstruct(Map.of(),null);for(int i=0;i<got.length;i++)check(Math.abs(got[i]-raw.channels()[1][slice.startFrame()+i]/32768.0)<1e-9);check(Files.mismatch(b.file(),fixture("Continu"))==-1);})
    );}
    private static void near(double[] a,double[] b,double tol){check(a.length==b.length);for(int i=0;i<a.length;i++)if(Math.abs(a[i]-b[i])>tol)throw new AssertionError("sample "+i+": "+a[i]+" != "+b[i]);}
    private static MathematicalSynth.Parameters parameters(List<MathematicalSynth.Partial> parts,MathematicalSynth.Envelope e,double lambda){return new MathematicalSynth.Parameters(250,1,8000,.5,e,lambda,0,0,0,0,parts);}
    static synchronized void cleanup()throws IOException{
        if(temp!=null&&Files.exists(temp))try(var files=Files.walk(temp)){for(Path p:files.sorted(Comparator.reverseOrder()).collect(java.util.stream.Collectors.toList()))Files.deleteIfExists(p);}
        temp=null;a=null;b=null;
    }
    public static void main(String[] args)throws Exception{
        int pass=0,fail=0;
        try{for(var c:cases()){try{c.test().run();pass++;System.out.println("PASS "+c.name());}catch(Throwable e){fail++;System.err.println("FAIL "+c.name()+": "+e);e.printStackTrace();}}
        }finally{cleanup();}
        System.out.printf("LAB RESULT pass=%d fail=%d total=%d%n",pass,fail,pass+fail);if(fail>0)System.exit(1);
    }
}
