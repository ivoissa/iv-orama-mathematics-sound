package com.ivorama.sound.experiment;
import com.ivorama.sound.core.ExperimentConfig;
import com.ivorama.sound.spectral.SpectralAnalyzer;
import java.util.Locale;
import java.util.stream.Collectors;

public record ExperimentReport(String source,String sha256,int sampleRate,int channels,int frames,
    double durationSeconds,Double peakDbfs,Double rmsDbfs, long fullScaleSampleCount,
    ExperimentConfig config,SpectralAnalyzer.Result spectrum,AdvancedReport advanced,PatternReport pattern,PerceptionInfoReport perceptionInfo,DynamicsReport dynamics,HybridReport hybrid) {
    public ExperimentReport(String source,String sha256,int sampleRate,int channels,int frames,double durationSeconds,Double peakDbfs,Double rmsDbfs,long fullScaleSampleCount,ExperimentConfig config,SpectralAnalyzer.Result spectrum,AdvancedReport advanced,PatternReport pattern,PerceptionInfoReport perceptionInfo,DynamicsReport dynamics){
        this(source,sha256,sampleRate,channels,frames,durationSeconds,peakDbfs,rmsDbfs,fullScaleSampleCount,config,spectrum,advanced,pattern,perceptionInfo,dynamics,null);
    }
    public ExperimentReport(String source,String sha256,int sampleRate,int channels,int frames,double durationSeconds,Double peakDbfs,Double rmsDbfs,long fullScaleSampleCount,ExperimentConfig config,SpectralAnalyzer.Result spectrum,AdvancedReport advanced,PatternReport pattern,PerceptionInfoReport perceptionInfo){
        this(source,sha256,sampleRate,channels,frames,durationSeconds,peakDbfs,rmsDbfs,fullScaleSampleCount,config,spectrum,advanced,pattern,perceptionInfo,null);
    }
    public ExperimentReport(String source,String sha256,int sampleRate,int channels,int frames,double durationSeconds,Double peakDbfs,Double rmsDbfs,long fullScaleSampleCount,ExperimentConfig config,SpectralAnalyzer.Result spectrum,AdvancedReport advanced,PatternReport pattern){
        this(source,sha256,sampleRate,channels,frames,durationSeconds,peakDbfs,rmsDbfs,fullScaleSampleCount,config,spectrum,advanced,pattern,null);
    }
    public ExperimentReport(String source,String sha256,int sampleRate,int channels,int frames,double durationSeconds,Double peakDbfs,Double rmsDbfs,long fullScaleSampleCount,ExperimentConfig config,SpectralAnalyzer.Result spectrum,AdvancedReport advanced){
        this(source,sha256,sampleRate,channels,frames,durationSeconds,peakDbfs,rmsDbfs,fullScaleSampleCount,config,spectrum,advanced,null);
    }
    /** Legacy constructor: old callers can still build a base-only report. */
    public ExperimentReport(String source,String sha256,int sampleRate,int channels,int frames,double durationSeconds,Double peakDbfs,Double rmsDbfs,long fullScaleSampleCount,ExperimentConfig config,SpectralAnalyzer.Result spectrum){
        this(source,sha256,sampleRate,channels,frames,durationSeconds,peakDbfs,rmsDbfs,fullScaleSampleCount,config,spectrum,null);
    }
    private static String quote(String s) {
        var b=new StringBuilder("\"");
        for(char c:s.toCharArray()) {
            switch(c){case '\\'->b.append("\\\\"); case '"'->b.append("\\\""); default->{if(c<32)b.append(String.format(Locale.ROOT,"\\u%04x",(int)c));else b.append(c);}}
        }
        return b.append('"').toString();
    }
    private static String number(Double d){return d==null?"null":Double.toString(d);}
    public String toJson(){
        String peaks=spectrum.peaks().stream().map(p->"{\"bin\":"+p.bin()+",\"frequencyHz\":"+p.frequencyHz()+",\"fractionOfNonDcPower\":"+p.fractionOfNonDcPower()+"}").collect(Collectors.joining(","));
        return "{\n"+
            "\"schemaVersion\":6,\"engineVersion\":\"0.15.0-candidate\",\"source\":"+quote(source)+",\"sha256\":"+quote(sha256)+",\n"+
            "\"sampleRateHz\":"+sampleRate+",\"channels\":"+channels+",\"frames\":"+frames+",\"durationSeconds\":"+durationSeconds+",\n"+
            "\"peakDbfs\":"+number(peakDbfs)+",\"rmsDbfs\":"+number(rmsDbfs)+",\"fullScaleSampleCount\":"+fullScaleSampleCount+",\n"+
            "\"config\":{\"fftSize\":"+config.fftSize()+",\"hopSize\":"+config.hopSize()+",\"peakCount\":"+config.peakCount()+",\"maxWavBytes\":"+config.maxWavBytes()+",\"seedReserved\":"+config.seed()+"},\n"+
            "\"spectrum\":{\"window\":\"periodic Hann\",\"binWidthHz\":"+spectrum.binWidthHz()+",\"windowsPerChannel\":"+spectrum.windowsPerChannel()+",\"omittedTailFrames\":"+spectrum.omittedTailFrames()+",\"zeroPadded\":"+spectrum.zeroPadded()+",\"totalNonDcPower\":"+spectrum.totalNonDcPower()+",\"peaks\":["+peaks+"]},\n"+
            "\"advanced\":"+(advanced==null?"null":advanced.toJson())+",\n"+
            "\"pattern\":"+(pattern==null?"null":pattern.toJson())+",\n"+
            "\"perceptionInfo\":"+(perceptionInfo==null?"null":perceptionInfo.toJson())+",\n"+
            "\"dynamics\":"+(dynamics==null?"null":dynamics.toJson())+",\n"+
            "\"hybrid\":"+(hybrid==null?"null":hybrid.toJson())+",\n"+
            "\"osci\":null,\"osciStatus\":\"UNVALIDATED_NO_LISTENING_CALIBRATION\"\n}\n";
    }
}
