package com.ivorama.sound.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import com.ivorama.sound.lab.ResearchSound;
import java.util.Locale;
import java.util.function.DoubleSupplier;

/** Actual time-frequency-level data in a perspective waterfall, never a plate vibration model. */
final class Evolution3DView extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path ridge=new Path();
    private final ResearchSound.Spectrogram spec;
    private ResearchSound.EvolutionGrid grid;
    private final DoubleSupplier clock;
    private boolean following;
    private double manual=0;
    Evolution3DView(Context c,ResearchSound.Spectrogram spec,DoubleSupplier clock){
        super(c);this.spec=spec;this.clock=clock;band(false);
        setContentDescription("Évolution réelle du son en trois dimensions : temps, fréquence, niveau numérique");
    }
    void band(boolean full){grid=ResearchSound.evolutionGrid(spec,full?spec.rate()/2.0:2000,55,110);invalidate();}
    void position(double relative){manual=Math.max(0,Math.min(1,relative));following=false;invalidate();}
    void follow(){following=true;invalidate();}
    private float dp(float v){return v*getResources().getDisplayMetrics().density;}
    private String fmt(double v){return String.format(Locale.FRANCE,"%.2f",v);}
    private float px(double f,double t,float w){return (float)(w*(.12+.66*f+.15*(1-t)));}
    private float py(double t,double a,float h){return (float)(h*(.78-.29*(1-t)-.53*a));}
    private double height(double db){return Math.max(0,Math.min(1,(db+85)/85));}
    private void label(Canvas c,String s,float x,float y){p.setColor(0xffE8F0F7);p.setTextSize(dp(11));p.setStyle(Paint.Style.FILL);c.drawText(s,x,y,p);}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);c.drawColor(0xff101c30);float w=getWidth(),h=getHeight();double[][] data=grid.db();
        double now=following?clock.getAsDouble():Double.NaN;
        if(Double.isFinite(now)&&now>=0&&grid.endSeconds()>0)manual=Math.max(0,Math.min(1,now/grid.endSeconds()));
        int selected=0;for(int i=1;i<grid.seconds().length;i++)if(Math.abs(grid.seconds()[i]-manual*grid.endSeconds())<Math.abs(grid.seconds()[selected]-manual*grid.endSeconds()))selected=i;
        p.setColor(0xff52647A);p.setStrokeWidth(dp(1));
        c.drawLine(px(0,1,w),py(1,0,h),px(1,1,w),py(1,0,h),p);
        c.drawLine(px(0,1,w),py(1,0,h),px(0,0,w),py(0,0,h),p);
        c.drawLine(px(0,1,w),py(1,0,h),px(0,1,w),py(1,1,h),p);
        for(int row=0;row<data.length;row++){
            double t=grid.endSeconds()==0?0:grid.seconds()[row]/grid.endSeconds();
            ridge.rewind();ridge.moveTo(px(0,t,w),py(t,0,h));
            for(int k=0;k<data[row].length;k++){double f=grid.endHz()==0?0:grid.hz()[k]/grid.endHz();ridge.lineTo(px(f,t,w),py(t,height(data[row][k]),h));}
            ridge.lineTo(px(1,t,w),py(t,0,h));ridge.close();
            p.setStyle(Paint.Style.FILL);p.setColor(row==selected?0xB0F6BB5E:Color.HSVToColor(110,new float[]{(float)(265-85*t),.75f,.6f}));c.drawPath(ridge,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(row==selected?1.5f:.65f));p.setColor(row==selected?0xffFFDA91:Color.HSVToColor(new float[]{(float)(265-85*t),.75f,.9f}));c.drawPath(ridge,p);p.setStyle(Paint.Style.FILL);
        }
        // Draw selected spectrum again on top, so it remains visible regardless of depth.
        double t=grid.endSeconds()==0?0:grid.seconds()[selected]/grid.endSeconds();
        p.setColor(0xffFFE2A4);p.setStrokeWidth(dp(1.7f));
        for(int k=1;k<data[selected].length;k++){
            double f0=grid.endHz()==0?0:grid.hz()[k-1]/grid.endHz(),f1=grid.endHz()==0?0:grid.hz()[k]/grid.endHz();
            c.drawLine(px(f0,t,w),py(t,height(data[selected][k-1]),h),px(f1,t,w),py(t,height(data[selected][k]),h),p);
        }
        label(c,"0 dBFS",dp(5),py(1,1,h)-dp(5));label(c,"−85",dp(5),py(1,0,h)+dp(12));
        label(c,"0 Hz",px(0,1,w),h-dp(25));label(c,Math.round(grid.endHz())+" Hz",px(.74,1,w),h-dp(25));
        label(c,"Temps : 0 → "+fmt(grid.endSeconds())+" s",dp(10),dp(17));
        label(c,"Tranche : "+fmt(grid.seconds()[selected])+" s",dp(10),h-dp(6));
        if(following&&Double.isFinite(now)&&isShown())postInvalidateDelayed(120);
        else if(following)following=false;
    }
}
