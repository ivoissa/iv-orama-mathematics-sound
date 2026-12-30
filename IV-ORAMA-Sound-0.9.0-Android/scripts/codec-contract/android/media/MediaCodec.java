package android.media;
import java.io.*;
import java.nio.*;
/** Fake codec: format change, 2 stereo frames at non-zero offset, EOS. Test harness only. */
public final class MediaCodec {
    public static final int BUFFER_FLAG_END_OF_STREAM=4,BUFFER_FLAG_CODEC_CONFIG=2,INFO_OUTPUT_FORMAT_CHANGED=-2,INFO_TRY_AGAIN_LATER=-1;
    public static boolean released,stopped,badFormat;
    private boolean dataQueued,eosQueued,formatSent,dataSent;
    private MediaFormat format;
    public static final class BufferInfo {public int offset,size,flags;}
    public static MediaCodec createDecoderByType(String mime)throws IOException{released=false;stopped=false;return new MediaCodec();}
    public void configure(MediaFormat f,Object surface,Object crypto,int flags){format=f;}
    public void start(){}
    public int dequeueInputBuffer(long timeout){return 0;}
    public ByteBuffer getInputBuffer(int i){return ByteBuffer.allocate(16);}
    public void queueInputBuffer(int index,int offset,int size,long pts,int flags){if((flags&BUFFER_FLAG_END_OF_STREAM)!=0)eosQueued=true;else dataQueued=true;}
    public int dequeueOutputBuffer(BufferInfo info,long timeout){
        if(!formatSent){formatSent=true;if(badFormat)format.setInteger(MediaFormat.KEY_CHANNEL_COUNT,1);return INFO_OUTPUT_FORMAT_CHANGED;}
        if(dataQueued&&!dataSent){dataSent=true;info.offset=4;info.size=8;info.flags=0;return 0;}
        if(eosQueued){info.offset=0;info.size=0;info.flags=BUFFER_FLAG_END_OF_STREAM;return 1;}
        return INFO_TRY_AGAIN_LATER;
    }
    public MediaFormat getOutputFormat(){return format;}
    public MediaFormat getOutputFormat(int index){return format;}
    public ByteBuffer getOutputBuffer(int index){
        ByteBuffer b=ByteBuffer.allocate(16).order(ByteOrder.nativeOrder());
        b.position(4);b.putShort((short)1);b.putShort((short)-2);b.putShort((short)300);b.putShort((short)-400);b.position(4);b.limit(12);return b;
    }
    public void releaseOutputBuffer(int i,boolean render){}
    public void stop(){stopped=true;}
    public void release(){released=true;}
}
