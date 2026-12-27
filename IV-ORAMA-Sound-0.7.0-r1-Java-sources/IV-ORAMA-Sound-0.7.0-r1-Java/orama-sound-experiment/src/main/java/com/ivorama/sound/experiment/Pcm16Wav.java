package com.ivorama.sound.experiment;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Read-only RIFF/WAVE PCM16 little endian adapter. No synthesis or export. */
public final class Pcm16Wav {
    private Pcm16Wav() {}
    public record Recording(int sampleRate,short[][] channels) {
        public int frames(){return channels[0].length;}
        public double seconds(){return frames()/(double)sampleRate;}
    }
    public static Recording read(Path file,long maxBytes) throws IOException {
        try(var in=new RandomAccessFile(file.toFile(),"r")){
            long length=in.length();
            if(length<44 || length>maxBytes) throw new IOException("WAV length outside limits");
            if(!tag(in).equals("RIFF")) throw new IOException("Not RIFF PCM");
            long end=8+u32(in);
            if(end!=length || !tag(in).equals("WAVE")) throw new IOException("Malformed RIFF size/type");
            int channels=0,rate=0,align=0; long dataAt=-1,dataSize=-1;
            boolean foundFmt=false;
            while(in.getFilePointer()<end){
                if(end-in.getFilePointer()<8) throw new IOException("truncated chunk header");
                String type=tag(in);long size=u32(in),start=in.getFilePointer(),next=start+size+(size&1);
                if(next>end) throw new IOException("chunk exceeds RIFF");
                if(type.equals("fmt ")){
                    if(foundFmt || size<16) throw new IOException("invalid duplicate/short fmt");
                    foundFmt=true;
                    int format=u16(in); channels=u16(in);long rateLong=u32(in);long byteRate=u32(in);
                    align=u16(in);int bits=u16(in);
                    if(format!=1 || bits!=16 || channels<1 || channels>8 || rateLong<1 || rateLong>384000 ||
                            align!=channels*2 || byteRate!=rateLong*align) throw new IOException("unsupported or inconsistent PCM format");
                    rate=(int)rateLong;
                }else if(type.equals("data")){
                    if(dataAt>=0) throw new IOException("duplicate data chunk");
                    dataAt=start;dataSize=size;
                }
                in.seek(next);
            }
            if(!foundFmt || dataAt<0 || dataSize<=0 || dataSize%align!=0 ||
                    dataSize>Integer.MAX_VALUE) throw new IOException("missing or unaligned audio data");
            int frames=(int)(dataSize/align);
            short[][] samples=new short[channels][frames];
            in.seek(dataAt);
            byte[] buffer=new byte[align*4096];
            for(int base=0;base<frames;){
                int count=Math.min(4096,frames-base);in.readFully(buffer,0,count*align);
                var view=ByteBuffer.wrap(buffer,0,count*align).order(ByteOrder.LITTLE_ENDIAN);
                for(int i=0;i<count;i++) for(int c=0;c<channels;c++) samples[c][base+i]=view.getShort();
                base+=count;
            }
            return new Recording(rate,samples);
        }
    }
    private static String tag(RandomAccessFile r)throws IOException{byte[] b=new byte[4];r.readFully(b);return new String(b,StandardCharsets.US_ASCII);}
    private static int u16(RandomAccessFile r)throws IOException{return r.readUnsignedByte()|r.readUnsignedByte()<<8;}
    private static long u32(RandomAccessFile r)throws IOException{return Integer.toUnsignedLong(u16(r)|u16(r)<<16);}
}
