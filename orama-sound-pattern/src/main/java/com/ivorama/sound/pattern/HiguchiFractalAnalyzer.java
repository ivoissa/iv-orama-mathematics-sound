package com.ivorama.sound.pattern;
import com.ivorama.sound.core.Checks;
import java.util.*;

/** Finite-scale Higuchi length scaling descriptor, not proof of fractality. */
public final class HiguchiFractalAnalyzer{
    private HiguchiFractalAnalyzer(){}
    public record Scale(int k,double meanLength){}
    public record Result(String status,int samples,int maxScaleUsed,Double dimensionEstimate,Double rSquared,List<Scale> scales){
        public Result{scales=List.copyOf(scales);}
    }
    public static Result analyze(double[] values,int requestedMaxScale){
        Objects.requireNonNull(values);Checks.range("max scale",requestedMaxScale,2,64);
        if(values.length>2000)throw new IllegalArgumentException("max 2000 values");
        double max=0;for(double v:values){Checks.finite("value",v);max=Math.max(max,Math.abs(v));}
        if(values.length<12)return empty("INSUFFICIENT_SAMPLES",values.length);
        if(max==0||Arrays.stream(values).allMatch(v->v==values[0]))return empty("CONSTANT_OR_NO_VARIATION",values.length);
        int kmax=Math.min(requestedMaxScale,(values.length-1)/4);
        var scales=new ArrayList<Scale>();
        for(int k=1;k<=kmax;k++){
            double average=0;
            for(int m=0;m<k;m++){
                int count=(values.length-1-m)/k;double length=0;
                for(int j=1;j<=count;j++)length+=Math.abs(values[m+j*k]/max-values[m+(j-1)*k]/max);
                average+=length*(values.length-1.0)/(count*(double)k*k);
            }
            average/=k;
            if(average>0)scales.add(new Scale(k,average));
        }
        if(scales.size()<3)return new Result("INSUFFICIENT_NONZERO_SCALES",values.length,kmax,null,null,scales);
        double mx=0,my=0;for(var s:scales){mx-=StrictMath.log(s.k());my+=StrictMath.log(s.meanLength());}
        mx/=scales.size();my/=scales.size();double xx=0,xy=0,yy=0;
        for(var s:scales){double x=-StrictMath.log(s.k())-mx,y=StrictMath.log(s.meanLength())-my;xx+=x*x;xy+=x*y;yy+=y*y;}
        double slope=xy/xx;double r2=yy==0?0:Math.min(1,Math.max(0,xy*xy/(xx*yy)));
        return new Result("DESCRIPTIVE_SCALING_FIT",values.length,kmax,slope,r2,scales);
    }
    private static Result empty(String status,int n){return new Result(status,n,0,null,null,List.of());}
}
