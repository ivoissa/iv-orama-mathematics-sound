package android.media;
import java.io.*;
import java.nio.*;
/** Fake extractor: one input packet, then EOS; test harness only. */
public final class MediaExtractor {
    public static final int SAMPLE_FLAG_ENCRYPTED=2;
    public static boolean unsupported;
    public static String mime="audio/mpeg";
    public static boolean released;
    private boolean sent;
    public void setDataSource(FileDescriptor fd)throws IOException{released=false;if(!fd.valid())throw new IOException("invalid fd");}
    public int getTrackCount(){return 1;}
    public MediaFormat getTrackFormat(int i){MediaFormat f=new MediaFormat();f.setString(MediaFormat.KEY_MIME,unsupported?"audio/unknown":mime);f.setInteger(MediaFormat.KEY_SAMPLE_RATE,8000);f.setInteger(MediaFormat.KEY_CHANNEL_COUNT,2);return f;}
    public void selectTrack(int i){}
    public long getSampleSize(){return sent?-1:4;}
    public int readSampleData(ByteBuffer b,int offset){if(sent)return -1;b.putInt(offset,42);return 4;}
    public int getSampleFlags(){return 0;}
    public long getSampleTime(){return sent?-1:0;}
    public boolean advance(){sent=true;return false;}
    public void release(){released=true;}
}
