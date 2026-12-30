package android.media;
import java.util.*;
public final class MediaFormat {
    public static final String KEY_MIME="mime",KEY_SAMPLE_RATE="sample-rate",KEY_CHANNEL_COUNT="channel-count",KEY_PCM_ENCODING="pcm-encoding";
    private final Map<String,Object> values=new HashMap<>();
    public String getString(String k){return (String)values.get(k);}
    public int getInteger(String k){return (Integer)values.get(k);}
    public boolean containsKey(String k){return values.containsKey(k);}
    public void setInteger(String k,int v){values.put(k,v);}
    public void setString(String k,String v){values.put(k,v);}
}
