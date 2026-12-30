import java.nio.file.*;
import java.io.*;
import com.ivorama.sound.android.AndroidMp3Decoder;
import com.ivorama.sound.experiment.Pcm16Wav;
import android.media.MediaExtractor;
import android.media.MediaCodec;
/** Exercises real adapter against a deterministic fake codec, not Android runtime. */
public final class CodecContractTest {
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("codec-contract-");
        try{
            Path source=dir.resolve("input.mp3");Files.write(source,new byte[]{1,2,3,4});Path out=dir.resolve("result.wav");
            var decoder=new AndroidMp3Decoder();
            if(decoder.decode(source,out,()->false))throw new AssertionError("Unexpected truncation");
            var pcm=Pcm16Wav.read(out,1024);
            if(pcm.sampleRate()!=8000||pcm.frames()!=2||pcm.channels().length!=2||pcm.channels()[0][0]!=1||pcm.channels()[1][0]!=-2||pcm.channels()[0][1]!=300||pcm.channels()[1][1]!=-400)throw new AssertionError("PCM offset/channel mismatch");
            if(!MediaCodec.released||!MediaCodec.stopped||!MediaExtractor.released)throw new AssertionError("resource leak");
            System.out.println("PASS mock codec format, input/output EOS, nonzero offset, stereo PCM and cleanup");
            for(String[] pair:new String[][]{{"audio/flac","FLAC"},{"audio/mp4a-latm","AAC"},{"audio/vorbis","VORBIS"},{"audio/opus","OPUS"}}){
                MediaExtractor.mime=pair[0];var result=decoder.decodeWithFormat(source,dir.resolve(pair[1]+".wav"),()->false);if(!result.format().equals(pair[1]))throw new AssertionError("Wrong provenance");System.out.println("PASS mock "+pair[1]+" format routing");}
            MediaExtractor.mime="audio/mpeg";
            MediaExtractor.unsupported=true;
            try{decoder.decode(source,dir.resolve("bad.wav"),()->false);throw new AssertionError("Unsupported accepted");}catch(IOException expected){}
            if(!MediaExtractor.released||Files.exists(dir.resolve("bad.wav")))throw new AssertionError();
            MediaExtractor.unsupported=false;
            MediaCodec.badFormat=true;
            try{decoder.decode(source,dir.resolve("badformat.wav"),()->false);throw new AssertionError("Changed format accepted");}catch(IOException expected){}
            if(!MediaCodec.released||!MediaCodec.stopped||!MediaExtractor.released)throw new AssertionError();
            System.out.println("PASS mock unsupported format and changed PCM format rejected");
            try{decoder.decode(source,dir.resolve("cancel.wav"),()->true);throw new AssertionError("Cancel accepted");}catch(InterruptedIOException expected){}
            if(!MediaExtractor.released||Files.exists(dir.resolve("cancel.wav")))throw new AssertionError();
            System.out.println("PASS mock cancellation before decoding");
        }finally{try(var files=Files.list(dir)){for(Path p:files.toArray(Path[]::new))Files.deleteIfExists(p);}Files.deleteIfExists(dir);}
    }
}
