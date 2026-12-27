package com.ivorama.sound.lab;
import com.ivorama.sound.lab.BlindTrial.*;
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
        new Case("lab.controls.invalid-range",()->{load();reject(IllegalArgumentException.class,()->LabControls.reweight(a.report(),0));reject(IllegalArgumentException.class,()->LabControls.reweight(a.report(),100));})
    );}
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
