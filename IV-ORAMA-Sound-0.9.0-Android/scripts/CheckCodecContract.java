import java.nio.file.*;
import java.util.*;
import javax.tools.ToolProvider;
import java.io.File;
class CheckCodecContract {
    public static void main(String[] args)throws Exception{
        Path output=Path.of("target/codec-contract");Files.createDirectories(output);
        List<String> options=new ArrayList<>(List.of("-source","17","-target","17","-encoding","UTF-8","-cp","target/offline-classes","-d",output.toString()));
        try(var files=Files.walk(Path.of("scripts/codec-contract"))){options.addAll(files.filter(p->p.toString().endsWith(".java")).map(Path::toString).toList());}
        options.add("app/src/main/java/com/ivorama/sound/android/AndroidMp3Decoder.java");
        if(ToolProvider.getSystemJavaCompiler().run(null,System.out,System.err,options.toArray(String[]::new))!=0)throw new AssertionError("Contract compile failed");
        int status=new ProcessBuilder("java","-cp",output+File.pathSeparator+"target/offline-classes","CodecContractTest").inheritIO().start().waitFor();
        if(status!=0)System.exit(status);
    }
}
