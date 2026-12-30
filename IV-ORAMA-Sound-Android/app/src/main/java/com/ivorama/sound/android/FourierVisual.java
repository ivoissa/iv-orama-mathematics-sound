package com.ivorama.sound.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import com.ivorama.sound.spectral.FourierFrame;
import java.util.List;
import java.util.Map;
import java.util.Locale;

/** Spectrum, component waveforms, partial sum and complete inverse, all from the actual FFT. */
final class FourierVisual extends View {
    private static final int[] COLORS={0xff087E84,0xff6742A8,0xffC56B18,0xff255B96};
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final FourierFrame frame;
    private final List<FourierFrame.Component> top;
    private final double[] original;
    private double[] reconstructed,partial;
    private double[][] component;
    private double[] selected;
    private int selectedBin=1;
    private final boolean spectrum;
    private boolean allBand;
    private int millis=20;
    private Map<Integer,FourierFrame.Edit> edits=Map.of();
    FourierVisual(Context context,FourierFrame frame,boolean spectrum){
        super(context);this.frame=frame;this.spectrum=spectrum;top=frame.strongest(4);
        original=spectrum?null:frame.reconstruct(Map.of(),null);
        if(!spectrum)update(Map.of(),top.get(0).bin());
        setContentDescription(spectrum?"Spectre de Fourier avant et après réglages":"Sinusoïdes séparées, somme partielle et reconstruction complète");
    }
    void fullBand(boolean v){allBand=v;invalidate();}
    void duration(int ms){millis=ms;invalidate();}
    private double multiplier(int k){var e=edits.get(k);return e==null?1:e.gain();}
    private double[] signal(FourierFrame.Component q){
        return frame.componentWave(q.bin(),edits.getOrDefault(q.bin(),new FourierFrame.Edit(1,0)));
    }
    void update(Map<Integer,FourierFrame.Edit> changes,int k){
        edits=Map.copyOf(changes);selectedBin=k;
        if(!spectrum){
            int n=frame.length();component=new double[top.size()][];partial=new double[n];
            for(int j=0;j<top.size();j++){component[j]=signal(top.get(j));for(int i=0;i<n;i++)partial[i]+=component[j][i];}
            selected=signal(frame.component(k));
            reconstructed=edits.isEmpty()?original:frame.reconstruct(edits,null);
        }
        invalidate();
    }
    private float dp(float x){return x*getResources().getDisplayMetrics().density;}
    private String fmt(double x,int decimals){return String.format(Locale.FRANCE,"%."+decimals+"f",x);}
    private void label(Canvas c,String s,float x,float y,int color){p.setColor(color);p.setTextSize(dp(11));c.drawText(s,x,y,p);}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);c.drawColor(0xffF1F6F9);float w=getWidth(),h=getHeight();
        if(spectrum){drawSpectrum(c,w,h);return;}
        int n=Math.min(frame.length(),Math.max(2,(int)Math.round(millis*frame.sampleRate()/1000.0)));
        float panel=h/8f;
        wave(c,"Référence — IFFT sans modification",original,null,n,0,panel,0xff162E40,false);
        for(int j=0;j<top.size();j++){var q=top.get(j);wave(c,"Composante "+(j+1)+" : "+fmt(q.hz(),1)+" Hz • A "+fmt(q.amplitude()*multiplier(q.bin()),5),component[j],null,n,(j+1)*panel,panel,COLORS[j],true);}
        var q=frame.component(selectedBin);
        wave(c,"Bin sélectionné : "+fmt(q.hz(),1)+" Hz • A "+fmt(q.amplitude()*multiplier(q.bin()),5),selected,null,n,5*panel,panel,0xff255B96,true);
        wave(c,"Somme des 4 composantes principales",partial,null,n,6*panel,panel,0xffC56B18,false);
        wave(c,"Fusion complète — bleu / référence grise",reconstructed,original,n,7*panel,panel,0xff087E84,false);
    }
    private double absolutePeak(double[] a,int n){double p=0;for(int i=0;i<n;i++)p=Math.max(p,Math.abs(a[i]));return p;}
    private void wave(Canvas c,String title,double[] a,double[] ref,int n,float y,float height,int color,boolean individual){
        float left=dp(8),right=getWidth()-dp(8),topY=y+dp(23),bottom=y+height-dp(14),mid=(topY+bottom)/2;
        double scale=individual?absolutePeak(a,n):Math.max(absolutePeak(original,n),Math.max(absolutePeak(partial,n),absolutePeak(reconstructed,n)));
        scale=Math.max(scale,1e-12);
        label(c,title,left,y+dp(13),0xff162E40);p.setColor(0xffD1E0E7);p.setStrokeWidth(1);c.drawLine(left,mid,right,mid,p);
        if(ref!=null)trace(c,ref,n,left,right,mid,(bottom-topY)*.45f,scale,0xff8C9AA5,dp(2.5f));
        trace(c,a,n,left,right,mid,(bottom-topY)*.45f,scale,color,dp(1.2f));
        label(c,"0",left,y+height-dp(2),0xff536879);
        String end=fmt(1000*(n-1)/(double)frame.sampleRate(),1)+" ms";p.setTextSize(dp(11));label(c,end,right-p.measureText(end),y+height-dp(2),0xff536879);
    }
    private void trace(Canvas c,double[] a,int n,float left,float right,float mid,float amp,double scale,int color,float stroke){
        p.setColor(color);p.setStrokeWidth(stroke);
        int width=Math.max(2,(int)(right-left));
        if(n<=width*2){for(int i=1;i<n;i++)c.drawLine(left+(i-1)*(right-left)/(n-1),mid-(float)(a[i-1]/scale)*amp,left+i*(right-left)/(n-1),mid-(float)(a[i]/scale)*amp,p);}
        else for(int x=0;x<width;x++){int lo=x*n/width,hi=(x+1)*n/width;double min=a[lo],max=min;for(int i=lo+1;i<hi;i++){min=Math.min(min,a[i]);max=Math.max(max,a[i]);}c.drawLine(left+x,mid-(float)(min/scale)*amp,left+x,mid-(float)(max/scale)*amp,p);}
    }
    private void drawSpectrum(Canvas c,float w,float h){
        int max=allBand?frame.size()/2:Math.min(frame.size()/2,(int)(2000/frame.binHz()));
        float left=dp(16),right=w-dp(12),topY=dp(22),bottom=h-dp(25);
        int columns=Math.max(2,(int)(right-left));
        double maxA=1e-12;
        for(int k=0;k<=max;k++){double a=frame.component(k).amplitude();maxA=Math.max(maxA,Math.max(a,a*multiplier(k)));}
        for(int x=0;x<columns;x++){
            int lo=x*(max+1)/columns,hi=Math.min(max+1,Math.max(lo+1,(x+1)*(max+1)/columns));double a=0,b=0;
            for(int k=lo;k<hi;k++){double v=frame.component(k).amplitude();a=Math.max(a,v);b=Math.max(b,v*multiplier(k));}
            p.setStrokeWidth(1);p.setColor(0xffA8B9C4);c.drawLine(left+x,bottom,left+x,bottom-(float)(a/maxA)*(bottom-topY),p);
            p.setColor(0xff087E84);c.drawLine(left+x,bottom,left+x,bottom-(float)(b/maxA)*(bottom-topY),p);
        }
        if(selectedBin<=max){float x=left+(right-left)*selectedBin/(float)max;p.setColor(0xffC56B18);p.setStrokeWidth(dp(1.2f));c.drawLine(x,topY,x,bottom,p);}
        label(c,"Amplitude max "+fmt(maxA,4),left,dp(15),0xff162E40);
        label(c,"0 Hz",left,h-dp(5),0xff536879);String end=fmt(max*frame.binHz(),0)+" Hz";p.setTextSize(dp(11));label(c,end,right-p.measureText(end),h-dp(5),0xff536879);
    }
}
