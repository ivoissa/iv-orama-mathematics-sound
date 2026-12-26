package com.ivorama.sound.android;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.*;
import android.widget.*;
import com.ivorama.sound.lab.*;
import com.ivorama.sound.lab.BlindTrial.*;
import com.ivorama.sound.experiment.ExperimentReport;
import com.ivorama.sound.evaluation.HybridEvaluator;
import java.io.*;
import java.nio.file.*;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public final class MainActivity extends Activity {
    private static final int PICK_WAV=100, EXPORT=101;
    private static final int INK=0xff162E40,TEAL=0xff087E84,MUTED=0xff536879,BG=0xffF5F7F9;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final LabClip[] clips=new LabClip[2];
    private final int[] weights={50,50};
    private final AtomicBoolean cancelled=new AtomicBoolean();
    private volatile boolean destroyed;
    private boolean busy,foreground,blind,exportPending;
    private int importSlot;
    private Path clipDirectory,sessions,exportFile;
    private BlindTrial trial;
    private MediaPlayer player;
    private AudioManager audio;
    private AudioFocusRequest focus;
    private boolean prepared,paused;
    private LinearLayout root,body;
    private TextView status,blindStatus,transport;
    private Button submit;
    private Spinner[][] votes;
    private Spinner preference;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);setVolumeControlStream(AudioManager.STREAM_MUSIC);
        audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        try{
            clipDirectory=Files.createTempDirectory(getCacheDir().toPath(),"orama-session-");
            sessions=getFilesDir().toPath().resolve("trials");
        }catch(IOException e){toast("Stockage privé indisponible");finish();return;}
        showLab();
    }
    @Override protected void onStart(){super.onStart();foreground=true;}
    @Override protected void onStop(){foreground=false;stopPlayback();super.onStop();}
    @Override protected void onDestroy(){
        destroyed=true;cancelled.set(true);stopPlayback();worker.shutdownNow();
        for(LabClip c:clips)delete(c);
        if(exportFile!=null&&exportFile.getParent().equals(clipDirectory))try{Files.deleteIfExists(exportFile);}catch(IOException ignored){}
        if(clipDirectory!=null)try{Files.deleteIfExists(clipDirectory);}catch(IOException ignored){}
        super.onDestroy();
    }
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private TextView text(String s,int size,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(3),0,dp(3));return t;
    }
    private void heading(LinearLayout p,String s,int size){TextView t=text(s,size,INK);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);p.addView(t);}
    private void note(LinearLayout p,String s){p.addView(text(s,14,MUTED));}
    private Button button(LinearLayout parent,String name,Runnable action,boolean enabled){
        Button b=new Button(this);b.setText(name);b.setAllCaps(false);b.setEnabled(enabled);b.setOnClickListener(v->action.run());parent.addView(b,new LinearLayout.LayoutParams(-1,-2));return b;
    }
    private LinearLayout card(){
        LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(16),dp(14),dp(16),dp(14));
        GradientDrawable g=new GradientDrawable();g.setColor(Color.WHITE);g.setCornerRadius(dp(18));g.setStroke(dp(1),0xffDDE5E9);c.setBackground(g);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(8),0,dp(8));body.addView(c,lp);return c;
    }
    private void page(String title,String subtitle){
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(BG);
        root.setOnApplyWindowInsetsListener((v,insets)->{
            var bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
        });
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(18),dp(18),dp(18),dp(24));scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,-1));setContentView(root);root.requestApplyInsets();
        heading(body,title,28);note(body,subtitle);
        status=text("",15,TEAL);status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);body.addView(status);
        transport=text("Lecture arrêtée",14,MUTED);transport.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);body.addView(transport);
    }
    private void showLab(){
        blind=false;page("ORAMA Sound Lab","Laboratoire acoustique • V0.7.0");
        note(body,"Importez deux WAV PCM16, mono ou stéréo, 8 à 48 kHz, max. 16 Mio et 60 s. Les fichiers restent inchangés.");
        button(body,"Pause / reprendre",this::togglePause,true);button(body,"Arrêter la lecture",this::stopPlayback,true);
        if(busy){status.setText("Import et analyse en cours…");button(body,"Annuler après le calcul en cours",()->{cancelled.set(true);status.setText("Annulation demandée ; attente de fin de calcul.");},true);}
        for(int slot=0;slot<2;slot++){
            final int i=slot;LinearLayout c=card();heading(c,"Son "+(i+1),20);
            button(c,"Importer un WAV",()->pick(i),!busy);
            button(c,i==0?"Charger le bol frappé (IA)":"Charger le bol continu (IA)",()->loadReference(i),!busy);
            LabClip clip=clips[i];
            if(clip!=null){
                c.addView(text(clip.label(),17,INK));note(c,format(clip.report().durationSeconds()," s")+" • "+clip.report().sampleRate()+" Hz • "+clip.report().channels()+" canal(aux)");
                button(c,"Écouter",()->play(clip.file(),null),!busy);
                button(c,"Retirer",()->{stopPlayback();delete(clips[i]);clips[i]=null;showLab();},!busy);
                showAnalysis(c,clip.report(),i);
                button(c,"Exporter l'analyse JSON",()->exportAnalysis(clip),!busy&&!exportPending);
            }else note(c,"Aucun fichier chargé.");
        }
        LinearLayout eval=card();heading(eval,"Évaluation A/B",20);
        note(eval,"L’ordre est aléatoire. Les noms et les mesures sont masqués jusqu’au vote. Vous connaissez toutefois les fichiers choisis : ce n'est pas un double aveugle.");
        button(eval,"Démarrer une écoute à l’aveugle",this::startBlind,!busy&&clips[0]!=null&&clips[1]!=null);
        button(eval,"Exporter une session enregistrée",this::chooseSession,!busy&&!exportPending);

    }
    private void showAnalysis(LinearLayout c,ExperimentReport r,int slot){
        heading(c,"Mesures acoustiques",18);
        var h=r.perceptionInfo().harmonicity();var rough=r.perceptionInfo().roughness();
        note(c,"Harmonicité hors pic dominant : "+percent(h.fractionOfOtherCandidatePowerMatched())+" — proximité des autres pics avec des multiples entiers d'une fréquence candidate. Ce n'est pas la consonance ressentie.");
        note(c,"Rugosité (proxy) : "+percent(rough.normalizedWeightedKernel())+" — potentiel d'interférences entre pics proches. Un indice bas n'est pas toujours préférable.");
        note(c,"Niveau RMS : "+format(r.rmsDbfs()," dBFS")+" — énergie moyenne du signal numérique, pas le volume réellement entendu.");
        var decay=r.advanced().temporal().decay();note(c,"Décroissance exponentielle : "+format(decay.acceptedLambdaPerSecond()," s⁻¹")+" — vitesse de diminution du niveau après son maximum, seulement si le modèle convient.");
        var st=r.dynamics().stft();note(c,"Entropie spectrale : "+percent(st.meanEntropy())+" — répartition plus ou moins dispersée de la puissance entre fréquences. Ni ordre ni désordre ne prédisent seuls la qualité.");
        note(c,"Flux spectral : "+percent(st.meanFlux())+" — changement du contenu fréquentiel entre fenêtres successives actives.");
        note(c,"FFT : "+r.config().fftSize()+" échantillons par fenêtre ; largeur des bins "+format(r.spectrum().binWidthHz()," Hz")+". La FFT décompose le signal en fréquences.");
        heading(c,"Pics du spectre moyenné",16);
        c.addView(new PeakChart(this,r.advanced().spectral().primary().candidates()),new LinearLayout.LayoutParams(-1,dp(130)));
        for(var p:r.advanced().spectral().primary().candidates())note(c,format(p.estimatedHz()," Hz")+" — "+percent(p.localPowerFraction())+" de la puissance non DC");
        heading(c,"Hypothèse de pondération",18);
        note(c,"Ce curseur change l’importance de l’harmonicité dans le composite, pas le son. La douceur reçoit le poids restant. Pas de note de beauté validée.");
        TextView w=text("",16,INK),score=text("",20,TEAL);c.addView(w);c.addView(score);
        SeekBar slider=new SeekBar(this);slider.setContentDescription("Poids de l'harmonicité, de 5 à 95 pour cent");slider.setMax(90);slider.setProgress(weights[slot]-5);c.addView(slider);
        Runnable update=()->{int n=weights[slot];w.setText("Harmonicité "+n+" % / douceur "+(100-n)+" %");var result=LabControls.reweight(r,n);
            score.setText(result.experimentalComposite()==null?"Indéterminé — "+reason(result.harmonicity().status()):"Composite exploratoire : "+format(result.experimentalComposite()," / 100"));};
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int progress,boolean user){weights[slot]=progress+5;update.run();}
            public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}
        });update.run();
        LinearLayout details=new LinearLayout(this);details.setOrientation(LinearLayout.VERTICAL);details.setVisibility(View.GONE);
        Button more=button(c,"Autres modèles mathématiques",()->details.setVisibility(details.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE),true);more.setContentDescription("Afficher ou masquer les autres mesures mathématiques");c.addView(details);
        var sym=r.pattern().symmetry();note(details,"Symétrie : "+percent(sym.score())+" — ressemblance entre le début et la fin inversée de l'enveloppe de niveau.");
        for(var study:r.pattern().ratios().studies()){
            String name=switch(study.model()){case "GOLDEN_RATIO"->"Nombre d’or";case "FIBONACCI_CONSECUTIVE"->"Fibonacci";case "DISTINCT_PRIME_RATIOS"->"Rapports de nombres premiers";default->study.model();};
            note(details,name+" : écart moyen "+format(study.meanErrorCents()," cents")+" — distance aux ratios de référence ; 100 cents = un demi-ton tempéré. Un faible écart ne prouve pas l'agrément.");
        }
        var info=r.perceptionInfo().information();
        note(details,"Entropie de Shannon : "+format(info.marginal()==null?null:info.marginal().bits()," bits")+" — diversité des niveaux sonores observés.");
        note(details,"Graphe : "+(info.graph()==null?"indéterminé":info.graph().directedEdges()+" transitions distinctes")+" — les niveaux sont des états reliés lorsqu'un passage est observé.");
        note(details,"Markov : "+format(info.markov()==null?null:info.markov().conditionalEntropyBits()," bits")+" — incertitude sur le niveau suivant, connaissant le niveau actuel.");
        var dyn=r.dynamics().dynamics();
        note(details,"Dimension de Higuchi : "+format(dyn.higuchi()==null?null:dyn.higuchi().dimensionEstimate(),"")+" — irrégularité de l'enveloppe mesurée à plusieurs échelles, pas preuve de fractalité.");
        note(details,"Entropie ordinale : "+percent(dyn.ordinal()==null?null:dyn.ordinal().normalized())+" — diversité des ordres locaux des niveaux.");
        note(details,"Récurrence : "+percent(dyn.recurrence()==null?null:dyn.recurrence().recurrenceRate())+" — fréquence de retours à des états voisins.");
        note(details,"Zêta et chaos logistique : références numériques théoriques, sans score d'harmonie sonore. Aucun de ces descripteurs ne reçoit de poids dans le composite.");
        note(c,"L'export JSON conserve le profil de référence 50/50 ; les essais de poids à l'écran ne modifient pas le rapport.");
    }
    private static String reason(HybridEvaluator.Status s){return switch(s){
        case LOW_SECONDARY_POWER->"énergie des autres pics insuffisante";case LOW_CANDIDATE_COVERAGE->"couverture trop faible";
        case NO_FULL_WINDOW->"fenêtre trop courte";case MISSING_FEATURE->"mesure manquante";case AVAILABLE->"autre critère indisponible";};}
    private static String format(Double d,String unit){return d==null?"indéterminé":String.format(Locale.FRANCE,"%.2f%s",d,unit);}
    private static String percent(Double d){return d==null?"indéterminé":format(d*100," %");}
    private void pick(int slot){
        stopPlayback();importSlot=slot;Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);
        try{startActivityForResult(i,PICK_WAV);}catch(RuntimeException e){toast("Sélecteur de fichiers indisponible");}
    }
    private String name(Uri uri){
        try(Cursor c=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){
            if(c!=null&&c.moveToFirst()){String s=c.getString(0);if(s!=null)return s;}
        }catch(RuntimeException ignored){}return "WAV importé";
    }
    @FunctionalInterface interface InputSource{InputStream open()throws IOException;}
    private void loadReference(int slot){
        String n=slot==0?"ORAMA-Bol-Tibetain-Frappe-IA.wav":"ORAMA-Bol-Tibetain-Continu-IA.wav";
        load(slot,n,()->getAssets().open(n));
    }
    private void load(int slot,String label,InputSource source){
        if(busy||destroyed||blind)return;stopPlayback();busy=true;cancelled.set(false);showLab();
        worker.execute(()->{
            LabClip clip=null;String error=null;
            try(InputStream in=source.open()){if(!cancelled.get())clip=LabImporter.load(in,clipDirectory,label);}
            catch(Exception e){delete(clip);clip=null;error=e.getMessage()==null?"Import impossible":e.getMessage();}
            final LabClip result=clip;final String failure=error;
            if(destroyed){delete(result);try{Files.deleteIfExists(clipDirectory);}catch(IOException ignored){}return;}
            runOnUiThread(()->{
                busy=false;if(destroyed||cancelled.get()){delete(result);if(destroyed){try{Files.deleteIfExists(clipDirectory);}catch(IOException ignored){}return;}}
                else if(result!=null){delete(clips[slot]);clips[slot]=result;weights[slot]=50;}
                showLab();status.setText(cancelled.get()?"Import annulé":failure!=null?"Import refusé : "+failure:"Analyse terminée");
            });
        });
    }
    private static void delete(LabClip c){if(c!=null)try{Files.deleteIfExists(c.file());}catch(IOException ignored){}}
    private void startBlind(){
        stopPlayback();try{trial=new BlindTrial(clips[0],clips[1],new SecureRandom());}catch(RuntimeException e){toast(e.getMessage());return;}
        blind=true;page("Écoute A/B","Ordre masqué • aucun score affiché");
        note(body,"Choisissez un volume confortable avant de commencer et ne le changez pas pendant la comparaison. Écoutez chaque fichier jusqu'à la fin. Les niveaux et durées d'origine ne sont pas normalisés. Gain de lecture fixe à 50 % pour les deux.");
        blindStatus=text("Aucun extrait terminé",16,TEAL);body.addView(blindStatus);
        for(Side side:Side.values())button(body,"Écouter "+side,()->play(trial.playbackFile(side),side),true);
        button(body,"Pause / reprendre",this::togglePause,true);button(body,"Arrêter",this::stopPlayback,true);
        votes=new Spinner[2][5];
        String[] criteria={"Agrément","Harmonie perçue","Douceur","Cohérence temporelle","Qualité technique"};
        for(int side=0;side<2;side++){
            LinearLayout c=card();heading(c,"Évaluer "+Side.values()[side],20);
            for(int j=0;j<5;j++){note(c,criteria[j]+" : 1 = très faible ; 7 = très élevé.");votes[side][j]=spinner(c,new String[]{"Indéterminé","1","2","3","4","5","6","7"},criteria[j]+" "+Side.values()[side]);}
        }
        LinearLayout c=card();heading(c,"Préférence",18);
        preference=spinner(c,new String[]{"Choisir…","A","B","Égalité","Indéterminé"},"Préférence A/B");
        submit=button(c,"Enregistrer et révéler",this::finishBlind,false);
        button(c,"Abandonner la session",()->{stopPlayback();trial=null;showLab();},true);
    }
    private Spinner spinner(LinearLayout c,String[] items,String name){
        Spinner s=new Spinner(this);s.setContentDescription(name);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,items);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);c.addView(s);return s;
    }
    private Ratings rating(int side){return new Ratings(value(votes[side][0]),value(votes[side][1]),value(votes[side][2]),value(votes[side][3]),value(votes[side][4]));}
    private static Integer value(Spinner s){int i=s.getSelectedItemPosition();return i<=0?null:i;}
    private void finishBlind(){
        if(trial==null||!trial.ready())return;
        int choice=preference.getSelectedItemPosition();if(choice<=0){toast("Sélectionnez une préférence ou Indéterminé");return;}
        stopPlayback();try{
            Path saved=trial.finish(sessions,rating(0),rating(1),Preference.values()[choice-1]);
            var a=trial.reveal(Side.A);var b=trial.reveal(Side.B);
            blind=false;page("Session enregistrée","Les identités peuvent maintenant être révélées.");
            for(LabClip clip:new LabClip[]{a,b}){LinearLayout c=card();heading(c,(clip==a?"A : ":"B : ")+clip.label(),18);
                note(c,"Harmonicité : "+percent(clip.report().perceptionInfo().harmonicity().fractionOfOtherCandidatePowerMatched()));note(c,"Composite 50/50 : "+format(clip.report().hybrid().result().experimentalComposite()," / 100"));}
            button(body,"Exporter la session CSV",()->export(saved,"text/csv"),true);
            button(body,"Retour au laboratoire",this::showLab,true);trial=null;
        }catch(Exception e){toast("Enregistrement refusé : "+e.getMessage());}
    }
    private void play(Path file,Side side){
        stopPlayback();if(!foreground||destroyed)return;
        try{
            var attrs=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
            focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT).setAudioAttributes(attrs).setOnAudioFocusChangeListener(change->{if(change<0)stopPlayback();}).build();
            if(audio.requestAudioFocus(focus)!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED){stopPlayback();toast("Lecture audio indisponible");return;}
            MediaPlayer m=new MediaPlayer();player=m;prepared=false;paused=false;m.setAudioAttributes(attrs);
            try(FileInputStream in=new FileInputStream(file.toFile())){m.setDataSource(in.getFD());}
            m.setOnPreparedListener(p->{if(player==p&&foreground&&!destroyed){try{prepared=true;p.setVolume(.5f,.5f);p.start();transport.setText("Lecture en cours");}catch(RuntimeException e){stopPlayback();toast("Lecture impossible");}}else if(player==p)stopPlayback();});
            m.setOnErrorListener((p,what,extra)->{if(player==p){stopPlayback();toast("Lecture WAV impossible");}return true;});
            m.setOnCompletionListener(p->{if(player!=p)return;
                stopPlayback();if(blind&&trial!=null&&side!=null){trial.markCompleted(side);blindStatus.setText("A : "+(trial.played(Side.A)?"écouté":"à écouter")+" • B : "+(trial.played(Side.B)?"écouté":"à écouter"));submit.setEnabled(trial.ready());}});
            transport.setText("Préparation de la lecture…");m.prepareAsync();
        }catch(IOException|RuntimeException e){stopPlayback();toast("Lecture WAV impossible");}
    }
    private void togglePause(){
        if(player==null||!prepared)return;try{if(paused){player.start();paused=false;transport.setText("Lecture en cours");}else{player.pause();paused=true;transport.setText("En pause");}}catch(RuntimeException e){stopPlayback();}
    }
    private void stopPlayback(){
        MediaPlayer old=player;player=null;prepared=false;paused=false;if(old!=null)old.release();
        if(transport!=null)transport.setText("Lecture arrêtée");
        if(focus!=null&&audio!=null){audio.abandonAudioFocusRequest(focus);focus=null;}
    }
    private void chooseSession(){
        if(sessions==null||!Files.isDirectory(sessions)){toast("Aucune session enregistrée");return;}
        try(var stream=Files.list(sessions)){
            Path[] entries=stream.filter(p->p.getFileName().toString().startsWith("trial-")&&p.toString().endsWith(".csv")).sorted().toArray(Path[]::new);
            if(entries.length==0){toast("Aucune session enregistrée");return;}
            String[] labels=java.util.Arrays.stream(entries).map(p->p.getFileName().toString()).toArray(String[]::new);
            new AlertDialog.Builder(this).setTitle("Choisir une session").setItems(labels,(d,which)->export(entries[which],"text/csv")).show();
        }catch(IOException e){toast("Lecture des sessions impossible");}
    }
    private void exportAnalysis(LabClip clip){
        try{Path f=Files.createTempFile(clipDirectory,"analysis-",".json");Files.write(f,clip.report().toJson().getBytes(java.nio.charset.StandardCharsets.UTF_8));export(f,"application/json");}
        catch(IOException e){toast("Rapport non exporté");}
    }
    private void export(Path file,String mime){
        if(exportPending)return;stopPlayback();exportFile=file;exportPending=true;
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(mime);i.putExtra(Intent.EXTRA_TITLE,file.getFileName().toString());try{startActivityForResult(i,EXPORT);}catch(RuntimeException e){exportPending=false;exportFile=null;if(file.getParent().equals(clipDirectory))try{Files.deleteIfExists(file);}catch(IOException ignored){}toast("Sélecteur de destination indisponible");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==PICK_WAV&&result==RESULT_OK&&data!=null&&data.getData()!=null){
            Uri uri=data.getData();load(importSlot,name(uri),()->getContentResolver().openInputStream(uri));
        }else if(request==EXPORT){
            Path f=exportFile;exportFile=null;exportPending=false;
            try{if(result==RESULT_OK&&data!=null&&data.getData()!=null&&f!=null){
                try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new IOException("Destination absente");Files.copy(f,out);}toast("Export effectué");
            }}catch(IOException|RuntimeException e){toast("Export non terminé");}
            finally{if(f!=null&&f.getParent().equals(clipDirectory))try{Files.deleteIfExists(f);}catch(IOException ignored){}}
        }
    }
    private void toast(String message){Toast.makeText(this,message==null?"Opération impossible":message,Toast.LENGTH_LONG).show();}
}
