package com.ivorama.sound.android;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.List;
import com.ivorama.sound.spectral.PeakRefiner;

/** Measured peak powers; log frequency axis and optional dB relative power (not dBFS). */
final class PeakChart extends View {
    private final List<PeakRefiner.Candidate> peaks;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean logarithmic=true;
    PeakChart(Context c,List<PeakRefiner.Candidate> peaks){
        super(c);this.peaks=List.copyOf(peaks);setContentDescription("Diagramme des pics spectraux. Les valeurs sont également listées en texte.");
    }
    void setLogarithmic(boolean value){logarithmic=value;invalidate();}
    private float dp(float v){return v*getResources().getDisplayMetrics().density;}
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        float left=dp(44),right=getWidth()-dp(14),top=dp(12),bottom=getHeight()-dp(28);
        if(right<=left||bottom<=top)return;
        canvas.drawColor(0xffF0F7FA);p.setTextSize(dp(10));
        for(int i=0;i<=4;i++){
            float y=bottom-(bottom-top)*i/4;
            p.setColor(0xffCFDFE8);p.setStrokeWidth(1);canvas.drawLine(left,y,right,y,p);
            p.setColor(0xff36566B);canvas.drawText(logarithmic?(-60+15*i)+" dB":(25*i)+"%",dp(3),y+dp(3),p);
        }
        if(peaks.isEmpty())return;
        double min=peaks.stream().mapToDouble(PeakRefiner.Candidate::estimatedHz).min().orElse(1);
        double max=peaks.stream().mapToDouble(PeakRefiner.Candidate::estimatedHz).max().orElse(min);
        double low=Math.log(min/1.2),high=Math.log(max*1.2);
        p.setStrokeWidth(dp(3));
        for(int i=0;i<peaks.size();i++){
            var peak=peaks.get(i);double fraction=peak.localPowerFraction();
            double val=logarithmic?(60+10*Math.log10(Math.max(1e-6,fraction)))/60:fraction;
            float x=(float)(left+(right-left)*(Math.log(peak.estimatedHz())-low)/(high-low));
            float y=(float)(bottom-(bottom-top)*Math.max(0,Math.min(1,val)));
            p.setColor(i==0?0xff087E84:0xff6742A8);canvas.drawLine(x,bottom,x,y,p);
        }
        p.setColor(0xff36566B);p.setTextSize(dp(10));canvas.drawText(String.format(java.util.Locale.FRANCE,"%.0f Hz",min),left,bottom+dp(16),p);
        String end=String.format(java.util.Locale.FRANCE,"%.0f Hz",max);canvas.drawText(end,right-p.measureText(end),bottom+dp(16),p);
    }
}
