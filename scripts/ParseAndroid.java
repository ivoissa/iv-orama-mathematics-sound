import java.nio.file.*;
import java.util.*;
import javax.tools.*;
import com.sun.source.util.JavacTask;
/** Syntax-only check. Android SDK linkage and execution still require an Android build. */
class ParseAndroid{
    public static void main(String[] args)throws Exception{
        var compiler=ToolProvider.getSystemJavaCompiler();
        var diagnostics=new DiagnosticCollector<JavaFileObject>();
        try(var manager=compiler.getStandardFileManager(diagnostics,null,java.nio.charset.StandardCharsets.UTF_8);
            var paths=Files.walk(Path.of("android-app/app/src/main/java"))){
            var files=paths.filter(p->p.toString().endsWith(".java")).toList();
            var job=(JavacTask)compiler.getTask(null,manager,diagnostics,List.of("-proc:none","-source","17"),null,manager.getJavaFileObjectsFromPaths(files));
            int count=0;for(var unit:job.parse())count++;
            for(var d:diagnostics.getDiagnostics())if(d.getKind()==Diagnostic.Kind.ERROR)throw new IllegalStateException(d.toString());
            System.out.println("PASS syntax-only parse "+count+" Android Java files; no Android symbol binding or runtime verification");
        }
    }
}
