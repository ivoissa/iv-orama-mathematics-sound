package com.ivorama.sound.android;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.List;
import com.ivorama.sound.spectral.PeakRefiner;

/** Measured peak powers; log frequency axis. Not a complete spectrum. */
final class PeakChart extends View {
    private final List<PeakRefiner.Candidate> peaks;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    PeakChart(Context c,List<PeakRefiner.Candidate> peaks){
        super(c);this.peaks=List.copyOf(peaks);setContentDescription("Diagramme des pics spectraux. Les valeurs sont également listées en texte.");
    }
    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        float left=38,right=getWidth()-20,top=14,bottom=getHeight()-40;
        if(right<=left||bottom<=top)return;
        p.setColor(Color.rgb(205,216,224));p.setStrokeWidth(1);
        for(int i=0;i<=4;i++){float y=bottom-(bottom-top)*i/4;canvas.drawLine(left,y,right,y,p);}
        p.setColor(Color.rgb(38,63,78));p.setTextSize(25);canvas.drawText("0",5,bottom,p);canvas.drawText("100%",1,top+20,p);
        if(peaks.isEmpty())return;
        double min=peaks.stream().mapToDouble(PeakRefiner.Candidate::estimatedHz).min().orElse(1);
        double max=peaks.stream().mapToDouble(PeakRefiner.Candidate::estimatedHz).max().orElse(min);
        double low=Math.log(min/1.2),high=Math.log(max*1.2);
        p.setColor(Color.rgb(8,126,132));p.setStrokeWidth(6);
        for(var peak:peaks){float x=(float)(left+(right-left)*(Math.log(peak.estimatedHz())-low)/(high-low));
            float y=(float)(bottom-(bottom-top)*peak.localPowerFraction());canvas.drawLine(x,bottom,x,y,p);}
        p.setColor(Color.rgb(38,63,78));p.setTextSize(25);canvas.drawText(String.format(java.util.Locale.FRANCE,"%.0f Hz",min),left,bottom+28,p);
        String end=String.format(java.util.Locale.FRANCE,"%.0f Hz",max);canvas.drawText(end,right-p.measureText(end),bottom+28,p);
    }
}
