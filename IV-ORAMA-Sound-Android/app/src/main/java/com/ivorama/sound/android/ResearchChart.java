package com.ivorama.sound.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import com.ivorama.sound.lab.ResearchSound;

/** Mathematical raster and projected mesh; no simulation of sand dynamics. */
final class ResearchChart extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ResearchSound.Spectrogram spec;
    private final ResearchSound.Plate plate;
    private final int m,n;
    private final double mix;
    private final boolean three;
    private java.util.function.DoubleSupplier playback;
    private int selectedT=-1,selectedK=-1;
    private boolean animation=false;
    private double[][] shape;
    void animate(boolean enabled){animation=enabled;invalidate();}
    void playback(java.util.function.DoubleSupplier clock){playback=clock;}
    ResearchChart(Context c,ResearchSound.Spectrogram s){super(c);spec=s;plate=null;m=n=0;mix=0;three=false;setContentDescription("Spectrogramme temps-fréquence");}
    ResearchChart(Context c,ResearchSound.Plate plate,int m,int n,double mix,boolean three){super(c);spec=null;this.plate=plate;this.m=m;this.n=n;this.mix=mix;this.three=three;if(three){int steps=Math.max(32,Math.min(64,Math.max(m,n)*5));shape=new double[steps+1][steps+1];for(int y=0;y<=steps;y++)for(int x=0;x<=steps;x++)shape[y][x]=ResearchSound.surface(plate,m,n,x/(double)steps,y/(double)steps,mix);}setContentDescription(three?"Surface vibrante en perspective, animation ralentie":"Lignes nodales théoriques");}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);float w=getWidth(),h=getHeight();c.drawColor(0xff101c30);
        if(spec!=null){double[][] d=spec.db();int bins=Math.min(d[0].length,300); // display only lowest bins, explicit in label
            for(int t=0;t<d.length;t++)for(int k=0;k<bins;k++){float v=(float)Math.max(0,Math.min(1,(d[t][k]+85)/85));p.setColor(Color.HSVToColor(new float[]{240-240*v,.9f,.15f+.85f*v}));c.drawRect(t*w/d.length,h-(k+1)*h/bins,(t+1)*w/d.length,h-k*h/bins,p);}
            if(selectedT>=0){float xx=(selectedT+.5f)*w/d.length,yy=h-(selectedK+.5f)*h/bins;p.setColor(Color.WHITE);p.setStrokeWidth(1);c.drawLine(xx,0,xx,h,p);c.drawLine(0,yy,w,yy,p);p.setColor(0xff101c30);c.drawRect(0,0,w,30,p);p.setColor(Color.WHITE);p.setTextSize(15);c.drawText(String.format(java.util.Locale.FRANCE,"%.2f s  |  %.1f Hz  |  %.1f dBFS",selectedT*spec.hop()/(double)spec.rate(),selectedK*spec.rate()/(double)spec.fft(),d[selectedT][selectedK]),8,21,p);}
            return;}
        if(!three){int size=120;for(int y=0;y<size;y++)for(int x=0;x<size;x++){double z=ResearchSound.surface(plate,m,n,(x+.5)/size,(y+.5)/size,mix);p.setColor(Math.abs(z)<.035?0xffFFF3C7:Color.HSVToColor(new float[]{z>0?181:264,.55f,(float)(.22+.65*Math.abs(z))}));c.drawRect(x*w/size,y*h/size,(x+1)*w/size+1,(y+1)*h/size+1,p);}return;}
        double seconds=playback==null?-1:playback.getAsDouble();
        double phase=animation?Math.cos(2*Math.PI*(seconds>=0?seconds/1.8:android.os.SystemClock.uptimeMillis()/1800.0)):1;
        int size=shape.length-1;
        android.graphics.Path face=new android.graphics.Path();
        // Draw far to near (increasing x+y). Solid lobes, shaded by signed mode height.
        for(int depth=0;depth<=2*(size-1);depth++)for(int x=Math.max(0,depth-size+1);x<=Math.min(size-1,depth);x++){
            int y=depth-x;double a=shape[y][x],b=shape[y][x+1],d=shape[y+1][x],e=shape[y+1][x+1],mean=(a+b+d+e)*.25*phase;
            float hue=mean>=0?180:265;
            float brightness=(float)Math.min(1,.35+.50*Math.abs(mean)+.15*Math.abs((a-b+d-e)*phase));
            p.setColor(Math.abs(mean)<.035?0xffE9DAB2:Color.HSVToColor(new float[]{hue,.65f,brightness}));
            face.rewind();point(face,x,y,size,a*phase,w,h,true);point(face,x+1,y,size,b*phase,w,h,false);point(face,x+1,y+1,size,e*phase,w,h,false);point(face,x,y+1,size,d*phase,w,h,false);face.close();
            p.setStyle(Paint.Style.FILL);c.drawPath(face,p);
            p.setStyle(Paint.Style.STROKE);p.setColor(0x44333D50);p.setStrokeWidth(.65f);c.drawPath(face,p);p.setStyle(Paint.Style.FILL);
        }
        if(animation&&isShown())postInvalidateDelayed(70);
    }
    private void point(android.graphics.Path path,int x,int y,int size,double z,float w,float h,boolean first){
        double a=x/(double)size,b=y/(double)size;float px=(float)(w*(.5+.45*(a-b))),py=(float)(h*(.25+.25*(a+b)-.22*z));
        if(first)path.moveTo(px,py);else path.lineTo(px,py);
    }
    @Override public boolean onTouchEvent(android.view.MotionEvent e){
        if(spec==null)return super.onTouchEvent(e);
        if(e.getAction()==android.view.MotionEvent.ACTION_DOWN||e.getAction()==android.view.MotionEvent.ACTION_MOVE||e.getAction()==android.view.MotionEvent.ACTION_UP){
            int bins=Math.min(spec.db()[0].length,300);
            selectedT=Math.max(0,Math.min(spec.db().length-1,(int)(e.getX()/getWidth()*spec.db().length)));
            selectedK=Math.max(0,Math.min(bins-1,(int)((1-e.getY()/getHeight())*bins)));
            setContentDescription(String.format(java.util.Locale.FRANCE,"Spectrogramme %.2f secondes, %.1f Hz, %.1f dBFS",selectedT*spec.hop()/(double)spec.rate(),selectedK*spec.rate()/(double)spec.fft(),spec.db()[selectedT][selectedK]));
            if(e.getAction()==android.view.MotionEvent.ACTION_UP)performClick();invalidate();return true;
        }return super.onTouchEvent(e);
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
