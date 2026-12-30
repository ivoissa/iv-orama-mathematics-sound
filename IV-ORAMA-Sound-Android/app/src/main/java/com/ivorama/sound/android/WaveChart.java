package com.ivorama.sound.android;
import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Real min/max waveform, bounded to 2048 buckets. */
final class WaveChart extends View{
    private final double[] low,high;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    WaveChart(Context c,double[] samples,double gain){
        super(c);int count=Math.min(2048,samples.length);low=new double[count];high=new double[count];
        for(int x=0;x<count;x++){
            int a=(int)((long)x*samples.length/count),b=(int)((long)(x+1)*samples.length/count);
            for(int i=a;i<b;i++){double v=samples[i]*gain;low[x]=Math.min(low[x],v);high[x]=Math.max(high[x],v);}
        }
        setContentDescription("Forme d’onde temporelle réelle");
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);int w=getWidth(),h=getHeight();if(w<2||h<2||low.length==0)return;
        c.drawColor(0xffF0F7FA);p.setColor(0xffB9D3DC);p.setStrokeWidth(1);c.drawLine(0,h/2f,w,h/2f,p);
        p.setColor(0xff087E84);p.setStrokeWidth(1.5f);
        for(int x=0;x<w;x++){
            int a=(int)((long)x*low.length/w),b=Math.max(a+1,(int)((long)(x+1)*low.length/w));
            double lo=0,hi=0;for(int i=a;i<Math.min(b,low.length);i++){lo=Math.min(lo,low[i]);hi=Math.max(hi,high[i]);}
            c.drawLine(x,(float)(h/2.0-hi*h*.45),x,(float)(h/2.0-lo*h*.45),p);
        }
    }
}
