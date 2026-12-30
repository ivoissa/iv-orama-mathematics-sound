package com.ivorama.sound.android;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.text.style.ForegroundColorSpan;
import android.text.InputType;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import com.ivorama.sound.spectral.FourierFrame;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public final class MainActivity extends Activity {
    private static final int PICK_AUDIO=100, EXPORT=101;
    private static final int INK=0xff162E40,TEAL=0xff087E84,MUTED=0xff536879,BG=0xffEEF4F8,BLUE=0xff255B96,PURPLE=0xff6742A8;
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
    private boolean studioBusy;
    private Path studioFile,studioPreview,playingFile;
    private String studioLabel,studioRecipe;
    private SoundWav.Slice fourierSlice;
    private final Map<Integer,FourierFrame.Edit> fourierEdits=new HashMap<>();
    private int fourierSlot,fourierChannel,selectedBin=1;
    private double fourierPosition;
    private LinearLayout studioOutput;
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
        deleteStudio();
        if(exportFile!=null&&exportFile.getParent().equals(clipDirectory))try{Files.deleteIfExists(exportFile);}catch(IOException ignored){}
        if(clipDirectory!=null)try{Files.deleteIfExists(clipDirectory);}catch(IOException ignored){}
        super.onDestroy();
    }
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private TextView text(String s,int size,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(3),0,dp(3));return t;
    }
    private void heading(LinearLayout p,String s,int size){TextView t=text(s,size,size>=24?INK:TEAL);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);p.addView(t);}
    private void note(LinearLayout p,String s){
        TextView t=text(s,14,MUTED);int split=s.indexOf(" — ");
        if(split>0){SpannableString styled=new SpannableString(s);styled.setSpan(new StyleSpan(Typeface.BOLD),0,split,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);styled.setSpan(new ForegroundColorSpan(INK),0,split,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);t.setText(styled);}
        p.addView(t);
    }
    private Button button(LinearLayout parent,String name,Runnable action,boolean enabled){
        Button b=new Button(this);b.setText(name);b.setAllCaps(false);b.setEnabled(enabled);
        int color=name.contains("Fourier")?BLUE:name.contains("synthèse")||name.contains("mathématique")?PURPLE:TEAL;
        b.setBackgroundTintList(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{0xffDDE5E9,color}));
        b.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{0xff66788A,Color.WHITE}));b.setOnClickListener(v->action.run());parent.addView(b,new LinearLayout.LayoutParams(-1,-2));return b;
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
        if(!blind)button(body,"Dictionnaire mathématique et audio",this::showDictionary,true);
    }
    private static String searchKey(String value){
        return java.text.Normalizer.normalize(value,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+","").toLowerCase(Locale.ROOT);
    }
    private void showDictionary(){
        final ArrayList<String[]> entries=new ArrayList<>();
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(getAssets().open("glossaire.tsv"),java.nio.charset.StandardCharsets.UTF_8))){
            for(String line;(line=reader.readLine())!=null;){String[] pair=line.split("\t",2);if(pair.length==2)entries.add(pair);}
        }catch(IOException e){toast("Dictionnaire indisponible");return;}
        entries.sort(java.util.Comparator.comparing(pair->searchKey(pair[0])));
        LinearLayout shell=new LinearLayout(this);shell.setOrientation(LinearLayout.VERTICAL);shell.setPadding(dp(16),dp(8),dp(16),dp(8));
        EditText search=new EditText(this);search.setSingleLine(true);search.setHint("Rechercher : FFT, RMS, Chladni…");shell.addView(search);
        TextView count=text("",14,MUTED);shell.addView(count);
        ScrollView scroll=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);scroll.addView(list);
        shell.addView(scroll,new LinearLayout.LayoutParams(-1,dp(420)));
        Runnable filter=()->{String q=searchKey(search.getText().toString().trim());list.removeAllViews();int found=0;
            for(String[] pair:entries)if(searchKey(pair[0]+" "+pair[1]).contains(q)){heading(list,pair[0],17);note(list,pair[1]);found++;}
            count.setText(found+" / "+entries.size()+" termes");if(found==0)note(list,"Aucun terme trouvé.");scroll.scrollTo(0,0);};
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence a,int b,int c,int d){}public void onTextChanged(CharSequence a,int b,int c,int d){filter.run();}public void afterTextChanged(android.text.Editable e){}});
        filter.run();new AlertDialog.Builder(this).setTitle("Dictionnaire IV-ORAMA Sound").setView(shell).setPositiveButton("Fermer",null).show();
    }
    private void showLab(){
        blind=false;page("ORAMA Sound Lab","Analyse et synthèse mathématique • V0.15.1-candidat");
        button(body,"Créer un son mathématique",this::showSynthesis,!busy);
        button(body,"Laboratoire physique et cymatique",this::showResearch,!busy);
        note(body,"Importez WAV PCM16, MP3, FLAC, AAC, Ogg Vorbis/Opus, mono/stéréo, 8–48 kHz. WAV : 16 Mio et 60 s max. Formats encodés : 64 Mio max., seules les 60 premières secondes décodées sont analysées si le fichier est plus long. Les originaux restent inchangés.");
        button(body,"Pause / reprendre",this::togglePause,true);button(body,"Arrêter la lecture",this::stopPlayback,true);
        if(busy){status.setText("Import et analyse en cours…");button(body,"Annuler après le calcul en cours",()->{cancelled.set(true);status.setText("Annulation demandée ; attente de fin de calcul.");},true);}
        for(int slot=0;slot<2;slot++){
            final int i=slot;LinearLayout c=card();heading(c,"Son "+(i+1),20);
            button(c,"Importer un fichier audio",()->pick(i),!busy);
            button(c,"Charger le WAV de test (250 Hz)",()->load(i,"Test WAV 250 Hz",()->getAssets().open("ORAMA-Test-250Hz.wav")),!busy);
            button(c,"Charger le MP3 de test (250 Hz)",()->load(i,"Test MP3 250 Hz",()->getAssets().open("ORAMA-Test-250Hz.mp3"),true),!busy);
            button(c,i==0?"Charger le bol frappé (IA)":"Charger le bol continu (IA)",()->loadReference(i),!busy);
            LabClip clip=clips[i];
            if(clip!=null){
                c.addView(text(clip.label(),17,INK));note(c,format(clip.report().durationSeconds()," s")+" • "+clip.report().sampleRate()+" Hz • "+clip.report().channels()+" canal(aux)");
                if(clip.inputAudio()!=null){
                    note(c,"Source "+clip.inputAudio().format()+" — décodage PCM16 local, sans rééchantillonnage ni normalisation. Les mesures portent sur le signal décodé.");
                    if(clip.inputAudio().truncated())note(c,"Extrait — seules les 60 premières secondes décodées ont été conservées.");
                }
                button(c,"Écouter",()->play(clip.file(),null),!busy);
                button(c,"Retirer",()->{stopPlayback();delete(clips[i]);clips[i]=null;showLab();},!busy);
                button(c,"Atelier Fourier : décomposer / reconstruire",()->openFourier(i),!busy);
                showAnalysis(c,clip.report(),i);
                button(c,"Spectrogramme et analyse locale",()->showResearchAnalysis(i),!busy);
                button(c,"Exporter l'analyse JSON",()->exportAnalysis(clip),!busy&&!exportPending);
            }else note(c,"Aucun fichier chargé.");
        }
        LinearLayout eval=card();heading(eval,"Évaluation A/B",20);
        if(clips[0]!=null&&clips[1]!=null){
            heading(eval,"Comparaison chiffrée A / B",18);
            var a=clips[0].report();var b=clips[1].report();
            compareMeasure(eval,"RMS (dBFS)",a.rmsDbfs(),b.rmsDbfs());
            compareMeasure(eval,"Pic (dBFS)",a.peakDbfs(),b.peakDbfs());
            compareMeasure(eval,"Durée (s)",a.durationSeconds(),b.durationSeconds());
            var pa=a.perceptionInfo();var pb=b.perceptionInfo();
            if(pa!=null&&pb!=null){
                compareMeasure(eval,"Harmonicité hors pic dominant",pa.harmonicity().fractionOfOtherCandidatePowerMatched(),pb.harmonicity().fractionOfOtherCandidatePowerMatched());
                compareMeasure(eval,"Rugosité (proxy)",pa.roughness().normalizedWeightedKernel(),pb.roughness().normalizedWeightedKernel());
            }
            note(eval,"Δ = B − A. Les écarts ne définissent pas une préférence perceptive. Les niveaux, durées et codecs peuvent modifier ces mesures.");
        }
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
        PeakChart chart=new PeakChart(this,r.advanced().spectral().primary().candidates());
        Switch log=new Switch(this);log.setText("Afficher les faibles pics (échelle dB)");log.setTextColor(INK);log.setChecked(true);c.addView(log);
        log.setOnCheckedChangeListener((v,checked)->chart.setLogarithmic(checked));
        c.addView(chart,new LinearLayout.LayoutParams(-1,dp(155)));
        note(c,"Échelle dB des pics : 10 × log₁₀(part de puissance non DC), de −60 à 0 dB. Ce ne sont pas des dBFS.");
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
        heading(details,"Structures et rapports",16);
        var sym=r.pattern().symmetry();note(details,"Symétrie : "+percent(sym.score())+" — ressemblance entre le début et la fin inversée de l'enveloppe de niveau.");
        for(var study:r.pattern().ratios().studies()){
            String name=switch(study.model()){case "GOLDEN_RATIO"->"Nombre d’or";case "FIBONACCI_CONSECUTIVE"->"Fibonacci";case "DISTINCT_PRIME_RATIOS"->"Rapports de nombres premiers";default->study.model();};
            note(details,name+" : écart moyen "+format(study.meanErrorCents()," cents")+" — distance aux ratios de référence ; 100 cents = un demi-ton tempéré. Un faible écart ne prouve pas l'agrément.");
        }
        heading(details,"Information et transitions",16);
        var info=r.perceptionInfo().information();
        note(details,"Entropie de Shannon : "+format(info.marginal()==null?null:info.marginal().bits()," bits")+" — diversité des niveaux sonores observés.");
        note(details,"Graphe : "+(info.graph()==null?"indéterminé":info.graph().directedEdges()+" transitions distinctes")+" — les niveaux sont des états reliés lorsqu'un passage est observé.");
        note(details,"Markov : "+format(info.markov()==null?null:info.markov().conditionalEntropyBits()," bits")+" — incertitude sur le niveau suivant, connaissant le niveau actuel.");
        heading(details,"Dynamique et irrégularité",16);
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
        stopPlayback();importSlot=slot;Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"audio/*","application/octet-stream"});i.addCategory(Intent.CATEGORY_OPENABLE);
        try{startActivityForResult(i,PICK_AUDIO);}catch(RuntimeException e){toast("Sélecteur de fichiers indisponible");}
    }
    private String name(Uri uri){
        try(Cursor c=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){
            if(c!=null&&c.moveToFirst()){String s=c.getString(0);if(s!=null)return s;}
        }catch(RuntimeException ignored){}return "Audio importé";
    }
    @FunctionalInterface interface InputSource{InputStream open()throws IOException;}
    private void loadReference(int slot){
        String n=slot==0?"ORAMA-Bol-Tibetain-Frappe-IA.wav":"ORAMA-Bol-Tibetain-Continu-IA.wav";
        load(slot,n,()->getAssets().open(n));
    }
    private void load(int slot,String label,InputSource source){load(slot,label,source,false);}
    private void load(int slot,String label,InputSource source,boolean autoDecode){
        if(busy||destroyed||blind)return;stopPlayback();busy=true;cancelled.set(false);showLab();
        worker.execute(()->{
            LabClip clip=null;String error=null;
            try(InputStream in=source.open()){if(!cancelled.get())clip=autoDecode?AudioImport.load(in,clipDirectory,label,new AndroidMp3Decoder(),LabClip.Decoder.ANDROID_MEDIACODEC,cancelled::get):LabImporter.load(in,clipDirectory,label);}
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
            MediaPlayer m=new MediaPlayer();player=m;playingFile=file;prepared=false;paused=false;m.setAudioAttributes(attrs);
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
        MediaPlayer old=player;player=null;playingFile=null;prepared=false;paused=false;if(old!=null)old.release();
        if(transport!=null)transport.setText("Lecture arrêtée");
        if(focus!=null&&audio!=null){audio.abandonAudioFocusRequest(focus);focus=null;}
    }

    private void cleanPath(Path p){if(p!=null)try{Files.deleteIfExists(p);}catch(IOException ignored){}}
    private void deleteStudio(){cleanPath(studioFile);cleanPath(studioPreview);studioFile=null;studioPreview=null;studioRecipe=null;}
    private void closeStudio(){if(studioBusy){toast("Calcul en cours…");return;}stopPlayback();deleteStudio();fourierSlice=null;fourierEdits.clear();showLab();}
    private interface NumberLabel {String label(int n);}
    private SeekBar control(LinearLayout p,String title,int min,int max,int value,NumberLabel format){
        TextView label=text("",15,INK);p.addView(label);SeekBar bar=new SeekBar(this);
        bar.setMax(max-min);bar.setProgress(value-min);bar.setContentDescription(title);p.addView(bar);
        Runnable update=()->label.setText(title+" : "+format.label(bar.getProgress()+min));update.run();
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int progress,boolean user){update.run();}
            public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}
        });return bar;
    }
    private EditText field(LinearLayout p,String initial,boolean multi){
        EditText e=new EditText(this);e.setText(initial);e.setTextColor(INK);e.setTextSize(15);
        e.setInputType(multi?InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE:InputType.TYPE_CLASS_NUMBER);
        e.setSingleLine(!multi);p.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;
    }
    private static String partialText(List<MathematicalSynth.Partial> parts){
        StringBuilder b=new StringBuilder();for(var p:parts)b.append(String.format(Locale.ROOT,"%.9f;%.9f;%.4f%n",p.ratio(),p.amplitude(),p.phaseDegrees()));return b.toString().trim();
    }
    private static List<MathematicalSynth.Partial> parsePartials(String raw){
        ArrayList<MathematicalSynth.Partial> result=new ArrayList<>();
        for(String line:raw.split("\\r?\\n")){
            if(line.trim().isEmpty())continue;
            String[] v=line.trim().split(";",-1);if(v.length!=3)throw new IllegalArgumentException("Une ligne = rapport ; amplitude ; phase");
            result.add(new MathematicalSynth.Partial(decimal(v[0]),decimal(v[1]),decimal(v[2])));
        }
        return result;
    }
    private static double decimal(String s){return Double.parseDouble(s.trim().replace(',','.'));}
    private void studioTransport(){
        button(body,"Pause / reprendre",this::togglePause,true);
        button(body,"Arrêter la lecture",this::stopPlayback,true);
        button(body,"Retour au laboratoire",this::closeStudio,true);
    }
    private void compareMeasure(LinearLayout c,String label,Double a,Double b){
        note(c,label+" — A : "+format(a,"")+" | B : "+format(b,"")+" | Δ : "+format(a==null||b==null?null:b-a,""));
    }
    private void showResearch(){
        if(busy||studioBusy)return;
        stopPlayback();deleteStudio();page("Laboratoire physique","Oscillateurs, expériences numériques et figures nodales");studioTransport();
        LinearLayout c=card();heading(c,"Synthèse physique et mathématique",20);
        note(c,"Fréquence propre — nombre d'oscillations par seconde. Amortissement γ (s⁻¹) — vitesse de perte d'énergie mécanique, l'enveloppe libre sous-amortie décroît comme exp(-γt).");
        SeekBar hz=control(c,"Fréquence",100,1200,440,n->n+" Hz");
        SeekBar damping=control(c,"Amortissement",1,15,3,n->n+" s⁻¹");
        SeekBar index=control(c,"Indice FM",0,8,2,n->""+n);
        note(c,"FM — variation de phase sinusoïdale, qui crée des bandes latérales. Ce n'est pas une simulation mécanique.");
        String[] labels={"Oscillateur libre","Excitation continue (RK4)","Oscillateurs modaux","Synthèse FM","FM avec écho","Marche Markov sur graphe","Motif fractal"};
        for(int k=0;k<labels.length;k++){final int mode=k;button(c,labels[k],()->{
            double f=100+hz.getProgress(),g=1+damping.getProgress(),b=index.getProgress();int rate=24000;
            renderStudio(labels[mode],rate,()->switch(mode){
                case 0->ResearchSound.oscillator(rate,4,f,g);
                case 1->ResearchSound.forced(rate,4,f,g,f,10000);
                case 2->ResearchSound.modal(rate,4,f,g,new double[]{1,2.01,3.8},new double[]{1,.4,.2});
                case 3->ResearchSound.fm(rate,4,f,f/2,b);
                case 4->ResearchSound.echo(ResearchSound.fm(rate,4,f,f/2,b),rate,.18,.45);
                case 5->ResearchSound.walk(rate,24,42,f);
                default->ResearchSound.fractal(rate,5,f);
            },false,labels[mode]+" ; f="+f+" ; gamma="+g+" ; indice FM="+b+" ; seed=42 ; profondeur=5");
        },true);}
        LinearLayout opt=card();heading(opt,"Optimisation multicritère",20);
        note(opt,"Recherche sur grille — minimise l'erreur quadratique sur le RMS et le rapport RMS de fin/durée entière. Elle ne mesure pas la beauté.");
        SeekBar rms=control(opt,"RMS cible",1,50,10,n->String.format(Locale.ROOT,"%.2f",n/100.0));
        SeekBar tail=control(opt,"Rapport final",0,100,20,n->n+" %");
        TextView optResult=text("Aucun calcul pour le moment.",14,MUTED);
        button(opt,"Chercher et générer",()->{double f=100+hz.getProgress(),r=(rms.getProgress()+1)/100.0,t=tail.getProgress()/100.0;
            if(studioBusy)return;studioBusy=true;status.setText("Recherche sur grille…");
            worker.execute(()->{try{var fit=ResearchSound.fit(24000,f,r,t);runOnUiThread(()->{
                studioBusy=false;if(destroyed)return;optResult.setText("Amortissement retenu : "+format(fit.damping()," s⁻¹")+" ; gain "+format(fit.gain(),"")+" ; coût "+String.format(Locale.FRANCE,"%.6f",fit.cost())+" (initial "+String.format(Locale.FRANCE,"%.6f",fit.initialCost())+")");
                renderStudio("Oscillateur optimisé",24000,()->{double[] x=ResearchSound.oscillator(24000,1,f,fit.damping());for(int i=0;i<x.length;i++)x[i]*=fit.gain();return x;},false,"Grille déterministe ; f="+f+" ; RMS cible="+r+" ; rapport cible="+t+" ; "+fit);
            });}catch(Exception e){runOnUiThread(()->{studioBusy=false;status.setText("Optimisation refusée : "+e.getMessage());});}});
        },true);
        opt.addView(optResult);
        LinearLayout cym=card();heading(cym,"Cymatique : plaque carrée",20);
        note(cym,"Cette figure modélise une plaque, pas le contenu d’un fichier. Pour voir le son évoluer, utilise la vue 3D temps-fréquence dans l’analyse ou le résultat sonore.");
        note(cym,"Plaque mince simplement appuyée, aluminium théorique : 30 cm, 1 mm. Les lignes claires représentent les zones proches d'un nœud. Ce n'est pas une photo de sable ni un modèle de plaque libre.");
        SeekBar requested=control(cym,"Fréquence demandée",50,6500,535,n->n+" Hz");
        SeekBar mix=control(cym,"Mélange des modes dégénérés",-100,100,0,n->""+n/100.0);
        LinearLayout figure=new LinearLayout(this);figure.setOrientation(LinearLayout.VERTICAL);cym.addView(figure);
        Runnable draw=()->{var plate=new ResearchSound.Plate(.3,.3,.001,69e9,2700,.33);double f=50+requested.getProgress(),ratio=(mix.getProgress()-100)/100.0;int[] mn=plate.nearest(f);final double effectiveMix=ResearchSound.visualizationMix(mn[0],mn[1],ratio);figure.removeAllViews();
            note(figure,"Mode ("+mn[0]+", "+mn[1]+") — fréquence propre "+format(plate.frequency(mn[0],mn[1])," Hz")+" ; écart "+format(Math.abs(f-plate.frequency(mn[0],mn[1]))," Hz"));
            if(mn[0]==mn[1])note(figure,"Le mode diagonal est unique : le mélange avec lui-même est ignoré pour ne pas diminuer artificiellement le relief.");
            figure.addView(new ResearchChart(this,plate,mn[0],mn[1],effectiveMix,false),new LinearLayout.LayoutParams(-1,dp(300)));
            note(figure,"Perspective animée — oscillation volontairement ralentie ; l’horloge suit la lecture du son de plaque quand celui-ci est joué.");
            ResearchChart chart=new ResearchChart(this,plate,mn[0],mn[1],effectiveMix,true);
            final String plateLabel="Plaque "+mn[0]+","+mn[1];
            chart.playback(()->{try{return plateLabel.equals(studioLabel)&&studioFile!=null&&studioFile.equals(playingFile)&&prepared&&player!=null?player.getCurrentPosition()/1000.0:-1;}catch(RuntimeException e){return -1;}});
            note(figure,"Relief signé à amplitude maximale par défaut. Les crêtes et creux représentent la forme propre, à hauteur normalisée et non mesurée.");
            figure.addView(chart,new LinearLayout.LayoutParams(-1,dp(290)));
            Switch animate=new Switch(this);animate.setText("Animer le relief (ralenti)");figure.addView(animate);animate.setOnCheckedChangeListener((v,on)->chart.animate(on));
            button(figure,"Générer le son du mode propre",()->renderStudio(plateLabel,24000,()->ResearchSound.oscillator(24000,4,plate.frequency(mn[0],mn[1]),3),false,"Plaque simplement appuyée ; m="+mn[0]+" ; n="+mn[1]+" ; matériau théorique ; f="+plate.frequency(mn[0],mn[1])),true);};
        button(cym,"Calculer la figure 2D et 3D",draw,true);draw.run();
        studioOutput=card();heading(studioOutput,"Résultat sonore",20);note(studioOutput,"Génère un son pour l'écouter, l'exporter et l'analyser.");
    }
    private double evolutionClock(Path source,double start){
        try{
            if(!source.equals(playingFile)||player==null)return Double.NaN;
            if(!prepared)return -1;
            return Math.max(0,player.getCurrentPosition()/1000.0-start);
        }catch(RuntimeException e){return Double.NaN;}
    }
    private void addEvolution(LinearLayout parent,ResearchSound.Spectrogram spec,Path source,double start,String playbackLabel){
        heading(parent,"Évolution 3D du son",20);
        note(parent,"Temps en profondeur (début au fond, fin devant), fréquence de gauche à droite, niveau spectral en hauteur (−85 à 0 dBFS). Les crêtes représentent les composantes réelles du son qui apparaissent, évoluent ou s’éteignent. La réduction graphique conserve le maximum par groupe de cellules.");
        Evolution3DView chart=new Evolution3DView(this,spec,()->evolutionClock(source,start));
        parent.addView(chart,new LinearLayout.LayoutParams(-1,dp(300)));
        Switch band=new Switch(this);band.setText("Toute la bande fréquentielle (sinon 0–2 kHz)");parent.addView(band);band.setOnCheckedChangeListener((v,on)->chart.band(on));
        SeekBar cursor=new SeekBar(this);cursor.setMax(100);cursor.setProgress(0);cursor.setContentDescription("Explorer le temps");parent.addView(cursor);
        TextView time=text("Tranche sélectionnée : début",14,MUTED);parent.addView(time);
        cursor.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar bar,int progress,boolean user){chart.position(progress/100.0);time.setText("Tranche sélectionnée : "+progress+" %");}public void onStartTrackingTouch(SeekBar bar){}public void onStopTrackingTouch(SeekBar bar){}});
        button(parent,playbackLabel,()->{if(!studioBusy){play(source,null);chart.follow();}},true);
        note(parent,"Le curseur jaune suit la position du lecteur ; pendant la lecture du fichier source, les temps de cette vue sont relatifs à la fenêtre analysée.");
    }
    private void showResearchAnalysis(int slot){
        if(busy||studioBusy||clips[slot]==null)return;
        stopPlayback();page("Analyse temps-fréquence","STFT : FFT successives, fenêtre de Hann, amplitude en dBFS.");studioTransport();
        LabClip clip=clips[slot];LinearLayout c=card();heading(c,"Sélection de l'extrait",20);
        SeekBar start=control(c,"Début (secondes)",0,Math.max(1,(int)Math.ceil(clip.report().durationSeconds())-1),0,n->n+" s");
        SeekBar duration=control(c,"Durée",1,60,5,n->n+" s");
        SeekBar channel=control(c,"Canal (index)",0,Math.max(0,clip.report().channels()-1),0,n->""+n);
        LinearLayout results=card();button(c,"Calculer le spectrogramme",()->{
            if(studioBusy)return;studioBusy=true;status.setText("Calcul…");int a=start.getProgress(),d=1+duration.getProgress(),ch=channel.getProgress();
            worker.execute(()->{try{var ex=ResearchSound.excerpt(clip.file(),ch,a,d);var spec=ResearchSound.spectrogram(ex.samples(),ex.rate(),2048);var pitch=ResearchSound.pitch(ex.samples(),ex.rate());var blocks=ResearchSound.blocks(ex.samples(),ex.rate(),.5);var tonality=ResearchSound.tonality(ex.samples(),ex.rate());var tempo=ResearchSound.tempo(ex.samples(),ex.rate());
                runOnUiThread(()->{studioBusy=false;if(destroyed)return;results.removeAllViews();heading(results,"Spectrogramme",20);
                    note(results,"Touchez le graphique pour lire une cellule. Temps relatif à l’extrait de gauche à droite ; fréquences croissantes de bas en haut, 0 à "+format(299*ex.rate()/2048.0," Hz")+" ; bleu faible, rouge fort (-85 à 0 dBFS).");
                    results.addView(new ResearchChart(this,spec),new LinearLayout.LayoutParams(-1,dp(260)));
                    addEvolution(results,spec,clip.file(),a,"Écouter le fichier source et suivre le temps");
                    note(results,"Note monophonique estimée — "+pitch.note()+" ; "+format(pitch.hz()," Hz")+" ; corrélation "+format(pitch.confidence(),""));note(results,"Accord / tonalité suggérés — "+tonality.chord()+" / "+tonality.key()+" ; histogramme de hauteurs, résultat indicatif.");note(results,"Tempo — autocorrélation des attaques : "+(tempo.bpm()==0?"indéterminé":format(tempo.bpm()," BPM")));heading(results,"Mesures par blocs (0,5 s)",18);
                    for(var block:blocks)note(results,format(a+block.seconds()," s")+" : RMS "+format(block.measures().rms(),"")+" ; pic "+format(block.measures().peak(),""));
                    status.setText("Analyse terminée");});
            }catch(Exception e){runOnUiThread(()->{studioBusy=false;status.setText("Analyse refusée : "+e.getMessage());});}});
        },true);
        button(c,"Exporter / écouter l'extrait",()->{int a=start.getProgress(),d=1+duration.getProgress(),ch=channel.getProgress();renderStudio("Extrait sélectionné",clip.report().sampleRate(),()->ResearchSound.excerpt(clip.file(),ch,a,d).samples(),false,"start="+a+" ; duration="+d+" ; channel="+ch);},true);
        studioOutput=card();
    }
    private void showSynthesis(){
        if(busy||studioBusy)return;
        stopPlayback();deleteStudio();blind=false;page("Synthèse mathématique","Créer un son original, sans IA ni échantillon.");
        studioTransport();
        LinearLayout c=card();heading(c,"1 · Oscillateurs et enveloppe",20);
        note(c,"Fréquence de base — nombre de cycles par seconde (Hz). Un rapport est un multiplicateur de cette fréquence.");
        SeekBar hz=control(c,"Fréquence de base",40,1200,220,n->n+" Hz");
        SeekBar seconds=control(c,"Durée",2,100,40,n->String.format(Locale.FRANCE,"%.1f s",n/10.0));
        SeekBar volume=control(c,"Niveau de crête maximal",0,80,40,n->n+" %");
        note(c,"Enveloppe — évolution de l'amplitude. e⁻λt décrit une décroissance exponentielle ; λ = 0 donne un niveau constant hors attaque et relâchement.");
        SeekBar lambda=control(c,"Décroissance λ",0,100,7,n->String.format(Locale.FRANCE,"%.1f s⁻¹",n/10.0));
        SeekBar attack=control(c,"Attaque",0,200,20,n->n+" ms");
        SeekBar release=control(c,"Relâchement",0,200,80,n->n+" ms");
        note(c,"Trémolo — variation périodique du niveau, sans modifier la fréquence de l'oscillateur.");
        SeekBar tremHz=control(c,"Trémolo",0,100,0,n->String.format(Locale.FRANCE,"%.1f Hz",n/10.0));
        SeekBar depth=control(c,"Profondeur",0,100,0,n->n+" %");
        LinearLayout family=card();heading(family,"2 · Rapports mathématiques",20);
        var families=MathematicalSynth.Family.values();
        String[] names=new String[families.length];for(int i=0;i<names.length;i++)names[i]=families[i].label();
        Spinner mode=spinner(family,names,"Famille mathématique");
        note(family,"Harmoniques : 1, 2, 3… ; Pythagore : rapports rationnels en octaves ; φ : puissances du nombre d'or ; Fibonacci et premiers : multiples entiers expérimentaux.");
        SeekBar count=control(family,"Composantes",1,8,4,n->""+n);
        SeekBar slope=control(family,"Pente d'amplitude",0,30,10,n->String.format(Locale.FRANCE,"%.1f",n/10.0));
        SeekBar spread=control(family,"Écart de phase",0,360,180,n->(n-180)+"°");
        note(family,"Pente — amplitudes proportionnelles à 1/(rang^p). Phase — angle de départ d'une sinusoïde. Elle peut modifier la forme d'onde.");
        note(family,"Applique le modèle, puis personnalise chaque ligne si tu le souhaites. Format : rapport ; amplitude (0–1) ; phase (degrés), 16 lignes maximum.");
        EditText parts=field(family,partialText(MathematicalSynth.family(MathematicalSynth.Family.HARMONIC,4,1,0)),true);
        parts.setContentDescription("Composantes : rapport amplitude phase");
        button(family,"Appliquer le modèle aux composantes",()->{
            if(mode.getSelectedItemPosition()==MathematicalSynth.Family.CUSTOM.ordinal()){toast("Modifie directement les lignes");return;}
            parts.setText(partialText(MathematicalSynth.family(families[mode.getSelectedItemPosition()],count.getProgress()+1,slope.getProgress()/10.0,spread.getProgress()-180)));
        },true);
        button(family,"Exemple bol mathématique amorti",()->{
            hz.setProgress(220-40);seconds.setProgress(80-2);lambda.setProgress(12);parts.setText("1;1;0\n2.01;0.45;30\n2.76;0.28;-45\n3.98;0.12;90");
            toast("Hypothèse de timbre, pas un modèle physique validé.");
        },true);
        button(family,"Générer le son mathématique",()->{
            try{
                double duration=(seconds.getProgress()+2)/10.0,l=lambda.getProgress()/10.0;
                var parameters=new MathematicalSynth.Parameters(hz.getProgress()+40,duration,48000,volume.getProgress()/100.0,
                    l==0?MathematicalSynth.Envelope.CONSTANT:MathematicalSynth.Envelope.EXPONENTIAL,l,
                    attack.getProgress()/1000.0,release.getProgress()/1000.0,tremHz.getProgress()/10.0,depth.getProgress()/100.0,
                    parsePartials(parts.getText().toString()));
                renderStudio("Synthèse "+parameters.baseHz()+" Hz",parameters.sampleRate(),()->MathematicalSynth.render(parameters),false,parameters.toString()+"\nFormule : somme de sinusoïdes normalisée par la somme des amplitudes, enveloppe et trémolo.");
            }catch(RuntimeException e){toast("Paramètres : "+e.getMessage());}
        },true);
        studioOutput=card();heading(studioOutput,"3 · Résultat",20);note(studioOutput,"Génère le son pour voir sa forme d'onde et l'écouter.");
    }
    private void openFourier(int slot){
        if(busy||studioBusy||clips[slot]==null)return;
        stopPlayback();deleteStudio();fourierSlot=slot;fourierPosition=0;fourierChannel=0;fourierSlice=null;fourierEdits.clear();
        page("Atelier Fourier","Fenêtre locale, FFT et reconstruction inverse");
        studioTransport();LinearLayout c=card();heading(c,"Sélection de la fenêtre",20);
        note(c,"La FFT d'analyse moyenne le spectre du fichier. Ici la DFT rectangulaire conserve les phases d'une fenêtre de 16 384 échantillons, pour une reconstruction exacte de cette fenêtre, pas du fichier entier.");
        SeekBar pos=control(c,"Position de départ relative",0,100,0,n->n+" %");
        Spinner ch=spinner(c,clips[slot].report().channels()==1?new String[]{"Canal 1"}:new String[]{"Canal 1 (gauche)","Canal 2 (droite)"},"Canal à décomposer");
        button(c,"Décomposer la fenêtre (FFT)",()->requestFourier(pos.getProgress()/100.0,ch.getSelectedItemPosition()),true);
        note(c,"Les fenêtres courtes sont complétées par des zéros ; leur reconstruction exportée conserve leur vraie durée.");
    }
    private void requestFourier(double position,int channel){
        if(studioBusy)return;studioBusy=true;status.setText("Décomposition en cours…");
        final Path source=clips[fourierSlot].file();
        worker.execute(()->{
            SoundWav.Slice result=null;String error=null;
            try{result=SoundWav.extract(source,channel,position,16384);}catch(Exception e){error=e.getMessage();}
            final SoundWav.Slice completed=result;final String failure=error;
            runOnUiThread(()->{
                studioBusy=false;if(destroyed)return;
                if(completed==null){status.setText("FFT non disponible : "+failure);return;}
                fourierSlice=completed;fourierPosition=position;fourierChannel=channel;fourierEdits.clear();var top=completed.frame().strongest(8);
                selectedBin=top.get(0).bin();showFourierEditor();
            });
        });
    }
    private void showFourierEditor(){
        var frame=fourierSlice.frame();
        page("Atelier Fourier","Composantes, amplitudes, phases et reconstruction");studioTransport();
        LinearLayout info=card();heading(info,"Fenêtre spectrale",20);
        note(info,"Canal "+(fourierChannel+1)+" • début "+format(fourierSlice.startFrame()/(double)frame.sampleRate()," s")+" • "+frame.length()+" échantillons • résolution "+format(frame.binHz()," Hz"));
        note(info,"Chaque bin représente k × fréquence d'échantillonnage / N. Amplitude = force de la composante ; phase = angle de départ. Le signal est réel : la fréquence négative conjuguée est modifiée automatiquement.");
        note(info,"Les pics ci-dessous sont les huit bins les plus forts de cette fenêtre, pas nécessairement huit modes physiques. DC et Nyquist sont conservés sans édition.");
        List<FourierFrame.Component> top=frame.strongest(8);String[] names=new String[top.size()];
        for(int i=0;i<names.length;i++){var q=top.get(i);names[i]="Bin "+q.bin()+" — "+format(q.hz()," Hz")+" · A="+String.format(Locale.FRANCE,"%.5f",q.amplitude());}
        Spinner peaks=spinner(info,names,"Composantes fortes");
        heading(info,"Spectre complet de la fenêtre",18);
        note(info,"Fréquence en abscisse, amplitude en ordonnée : gris = avant ; turquoise = après ; orange = bin sélectionné.");
        FourierVisual spectrum=new FourierVisual(this,frame,true);info.addView(spectrum,new LinearLayout.LayoutParams(-1,dp(180)));
        Switch band=new Switch(this);band.setText("Afficher toute la bande jusqu’à Nyquist (sinon 0–2 kHz)");info.addView(band);band.setOnCheckedChangeListener((v,on)->spectrum.fullBand(on));
        LinearLayout vis=card();heading(vis,"Décomposition et fusion des signaux",20);
        note(vis,"Les quatre bins les plus forts sont dessinés séparément avec leurs amplitudes et phases réelles. Chaque composante a sa propre échelle verticale pour rester visible ; référence, somme partielle et fusion utilisent la même échelle.");
        note(vis,"La somme des quatre composantes est approximative ; la fusion complète utilise tous les coefficients, y compris DC et Nyquist. La référence est la fenêtre reconstruite sans édition. Le zoom temporel commence au début de la fenêtre.");
        FourierVisual waves=new FourierVisual(this,frame,false);vis.addView(waves,new LinearLayout.LayoutParams(-1,dp(880)));
        TextView time=text("Zoom temporel : 20 ms",14,MUTED);vis.addView(time);
        SeekBar zoom=new SeekBar(this);zoom.setMax(95);zoom.setProgress(15);zoom.setContentDescription("Zoom temporel de 5 à 100 ms");vis.addView(zoom);
        zoom.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar bar,int progress,boolean user){waves.duration(progress+5);time.setText("Zoom temporel : "+(progress+5)+" ms");}public void onStartTrackingTouch(SeekBar bar){}public void onStopTrackingTouch(SeekBar bar){}});
        LinearLayout edit=card();heading(edit,"Composante modifiable",20);
        note(edit,"Choisis un pic ou saisis n'importe quel bin de 1 à "+(frame.size()/2-1)+". Les réglages s'appliquent individuellement et se cumulent.");
        EditText bin=field(edit,Integer.toString(selectedBin),false);bin.setContentDescription("Indice de la composante FFT");
        TextView component=text("",15,BLUE);edit.addView(component);
        SeekBar gain=control(edit,"Gain",0,400,100,n->n+" %");
        SeekBar phase=control(edit,"Décalage de phase",0,360,180,n->(n-180)+"°");
        Runnable refresh=()->{
            var q=frame.component(selectedBin);var e=fourierEdits.getOrDefault(selectedBin,new FourierFrame.Edit(1,0));
            spectrum.update(fourierEdits,selectedBin);waves.update(fourierEdits,selectedBin);
            bin.setText(Integer.toString(selectedBin));gain.setProgress((int)Math.round(e.gain()*100));phase.setProgress((int)Math.round(e.phaseDegrees()+180));
            component.setText("Bin "+selectedBin+" • "+format(q.hz()," Hz")+" • amplitude "+String.format(Locale.FRANCE,"%.7f",q.amplitude())+" • phase d'origine "+format(Math.toDegrees(q.phaseRadians()),"°")+"\n"+fourierEdits.size()+" composante(s) modifiée(s)");
        };refresh.run();
        button(info,"Sélectionner le pic",()->{selectedBin=top.get(peaks.getSelectedItemPosition()).bin();refresh.run();},true);
        button(edit,"Sélectionner le bin saisi",()->{
            try{int k=Integer.parseInt(bin.getText().toString().trim());if(k<1||k>=frame.size()/2)throw new IllegalArgumentException("Bin hors plage");selectedBin=k;refresh.run();}
            catch(RuntimeException e){toast("Indice FFT invalide");}
        },true);
        button(edit,"Appliquer amplitude et phase",()->{
            fourierEdits.put(selectedBin,new FourierFrame.Edit(gain.getProgress()/100.0,phase.getProgress()-180));refresh.run();toast("Réglage mémorisé");
        },true);
        button(edit,"Réinitialiser toutes les composantes",()->{fourierEdits.clear();refresh.run();},true);
        button(edit,"Écouter la composante isolée",()->{int k=selectedBin;var edits=Map.copyOf(fourierEdits);renderStudio("Composante "+k,frame.sampleRate(),()->frame.reconstruct(edits,k),true,fourierRecipe(edits,"isolate "+k));},true);
        LinearLayout rec=card();heading(rec,"Reconstruction par FFT inverse",20);
        note(rec,"La FFT inverse recombine les composantes complexes. Sans édition, elle reproduit la fenêtre à l'erreur numérique près. Une audition normalisée répétée facilite l'écoute ; le WAV exporté reste la fenêtre brute, sans répétition.");
        button(rec,"Reconstruire la fenêtre originale",()->renderStudio("Fourier original",frame.sampleRate(),()->frame.reconstruct(Map.of(),null),true,fourierRecipe(Map.of(),"frame original")),true);
        button(rec,"Reconstruire avec les modifications",()->{var edits=Map.copyOf(fourierEdits);renderStudio("Fourier modifié",frame.sampleRate(),()->frame.reconstruct(edits,null),true,fourierRecipe(edits,"frame modified"));},true);
        note(rec,"Canal entier : reconstruction par fenêtres chevauchantes (50 %), avec fenêtre sinus et recombinaison pondérée. Les modifications d'un bin s'appliquent à toutes les fenêtres ; pas de normalisation si absence de surcharge.");
        button(rec,"Reconstruire le canal entier (original)",()->{
            Path source=clips[fourierSlot].file();int chan=fourierChannel;
            renderStudio("Canal original reconstruit",frame.sampleRate(),()->SoundWav.reconstructChannel(source,chan,frame.size(),Map.of()),false,fourierRecipe(Map.of(),"full original"));
        },true);
        button(rec,"Reconstruire le canal entier (modifié)",()->{
            Path source=clips[fourierSlot].file();int chan=fourierChannel;var edits=Map.copyOf(fourierEdits);
            renderStudio("Canal modifié reconstruit",frame.sampleRate(),()->SoundWav.reconstructChannel(source,chan,frame.size(),edits),false,fourierRecipe(edits,"full modified"));
        },true);
        button(rec,"Changer de fenêtre ou de canal",()->{if(!studioBusy)openFourier(fourierSlot);},true);
        studioOutput=card();heading(studioOutput,"Résultat sonore",20);note(studioOutput,"Lance une reconstruction ou une écoute isolée.");
    }
    private String fourierRecipe(Map<Integer,FourierFrame.Edit> edits,String mode){
        return "Mode="+mode+"\nSource SHA-256="+clips[fourierSlot].report().sha256()+"\nChannel="+fourierChannel+"\nStart frame="+fourierSlice.startFrame()+"\nFFT size="+fourierSlice.frame().size()+"\nEdits (bin, gain, phase degrees)="+new java.util.TreeMap<>(edits);
    }
    private interface Render {double[] render()throws IOException;}
    private void renderStudio(String label,int rate,Render renderer,boolean audition,String recipe){
        if(studioBusy)return;studioBusy=true;stopPlayback();status.setText("Calcul mathématique en cours…");
        final Path raw=clipDirectory.resolve("son-"+UUID.randomUUID()+".wav");
        final Path preview=audition?clipDirectory.resolve("ecoute-"+UUID.randomUUID()+".wav"):null;
        worker.execute(()->{
            double[] signal=null;double factor=1;String error=null;
            try{signal=renderer.render();factor=SoundWav.write(raw,rate,signal);if(preview!=null)SoundWav.write(preview,rate,SoundWav.preview(signal,rate));}
            catch(Exception e){error=e.getMessage()==null?"Calcul interrompu":e.getMessage();cleanPath(raw);cleanPath(preview);}
            if(destroyed){cleanPath(raw);cleanPath(preview);try{Files.deleteIfExists(clipDirectory);}catch(IOException ignored){}return;}
            final double[] result=signal;final double applied=factor;final String failure=error;
            runOnUiThread(()->{
                studioBusy=false;if(destroyed){cleanPath(raw);cleanPath(preview);return;}
                if(failure!=null){status.setText("Calcul refusé : "+failure);return;}
                deleteStudio();studioFile=raw;studioPreview=preview;studioLabel=label;studioRecipe="IV-ORAMA Sound 0.15.1-candidat\n"+recipe+"\nPCM gain="+applied+"\nSample rate="+rate+"\nFrames="+result.length+"\n";
                status.setText("Son disponible");studioOutput.removeAllViews();heading(studioOutput,label,20);
                note(studioOutput,format(result.length/(double)rate," s")+" • "+rate+" Hz • mono PCM16");
                note(studioOutput,"Gain de protection PCM : "+format(applied*100," %")+(audition?" • audition répétée normalisée à 40 % (différente du WAV exporté).":""));
                studioOutput.addView(new WaveChart(this,result,applied),new LinearLayout.LayoutParams(-1,dp(125)));
                button(studioOutput,"Écouter le résultat",()->play(studioPreview==null?studioFile:studioPreview,null),true);
                button(studioOutput,"Écouter le WAV brut",()->play(studioFile,null),true);
                LinearLayout evolution=new LinearLayout(this);evolution.setOrientation(LinearLayout.VERTICAL);
                button(studioOutput,"Visualiser l’évolution 3D du WAV",()->{
                    if(studioBusy||studioFile==null)return;Path source=studioFile;studioBusy=true;status.setText("Calcul de l’évolution 3D…");
                    worker.execute(()->{try{var ex=ResearchSound.excerpt(source,0,0,60);var sg=ResearchSound.spectrogram(ex.samples(),ex.rate(),2048);
                        runOnUiThread(()->{studioBusy=false;if(destroyed)return;evolution.removeAllViews();addEvolution(evolution,sg,source,0,"Écouter et suivre le WAV brut");status.setText("Évolution 3D disponible");});
                    }catch(Exception e){runOnUiThread(()->{studioBusy=false;if(!destroyed)status.setText("Analyse 3D refusée : "+e.getMessage());});}});
                },true);studioOutput.addView(evolution);
                button(studioOutput,"Exporter le WAV",()->{
                    if(studioBusy||exportPending)return;
                    Path copy=clipDirectory.resolve("export-"+UUID.randomUUID()+".wav");
                    try{Files.copy(studioFile,copy);export(copy,"audio/wav");}catch(IOException e){cleanPath(copy);toast("Export impossible");}
                },true);
                button(studioOutput,"Exporter les paramètres de l'expérience",()->{
                    if(studioBusy||exportPending||studioRecipe==null)return;
                    Path copy=clipDirectory.resolve("parametres-"+UUID.randomUUID()+".txt");
                    try{Files.write(copy,studioRecipe.getBytes(java.nio.charset.StandardCharsets.UTF_8),StandardOpenOption.CREATE_NEW);export(copy,"text/plain");}
                    catch(IOException e){cleanPath(copy);toast("Export impossible");}
                },true);
                for(int slot=0;slot<2;slot++){
                    final int dest=slot;
                    button(studioOutput,"Analyser dans Son "+(dest+1),()->{
                        if(studioBusy)return;Path input=studioFile;String name=studioLabel;
                        if(input!=null)load(dest,name,()->Files.newInputStream(input));
                    },true);
                }
                if(audition)play(preview,null);
            });
        });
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
        try{Path f=Files.createTempFile(clipDirectory,"analysis-",".json");Files.write(f,clip.analysisJson().getBytes(java.nio.charset.StandardCharsets.UTF_8));export(f,"application/json");}
        catch(IOException e){toast("Rapport non exporté");}
    }
    private void export(Path file,String mime){
        if(exportPending)return;stopPlayback();exportFile=file;exportPending=true;
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(mime);i.putExtra(Intent.EXTRA_TITLE,file.getFileName().toString());try{startActivityForResult(i,EXPORT);}catch(RuntimeException e){exportPending=false;exportFile=null;if(file.getParent().equals(clipDirectory))try{Files.deleteIfExists(file);}catch(IOException ignored){}toast("Sélecteur de destination indisponible");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==PICK_AUDIO&&result==RESULT_OK&&data!=null&&data.getData()!=null){
            Uri uri=data.getData();load(importSlot,name(uri),()->getContentResolver().openInputStream(uri),true);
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
