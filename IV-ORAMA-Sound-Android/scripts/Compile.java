import javax.tools.ToolProvider;
import java.util.*;
import java.nio.file.*;
import java.io.File;
import java.util.stream.Collectors;
/** Offline compiler, separate module output with declared dependency classpaths. */
class Compile {
    public static void main(String[] args) throws Exception {
        var compiler=ToolProvider.getSystemJavaCompiler();
        if(compiler==null) throw new IllegalStateException("JDK compiler module unavailable");
        var root=Path.of(".").toAbsolutePath().normalize();
        var output=root.resolve("target/offline-classes");
        var modules=root.resolve("target/offline-modules");
        // Fresh build, no old classes can mask missing dependencies.
        for(Path dir:List.of(output,modules)) if(Files.exists(dir))
            try(var paths=Files.walk(dir)){for(Path p:paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);}
        Files.createDirectories(output); Files.createDirectories(modules);
        boolean release=Files.isRegularFile(Path.of(System.getProperty("java.home"),"lib","ct.sym"));
        if(!release) System.out.println("WARNING: ct.sym absent; Java 17 syntax/bytecode target only, Java 17 API linkage not verified.");
        var graph=new LinkedHashMap<String,List<String>>();
        graph.put("core",List.of());graph.put("math",List.of("core"));
        graph.put("acoustics",List.of("core","math"));graph.put("spectral",List.of("core"));
        graph.put("harmony",List.of("core","acoustics","math"));graph.put("pattern",List.of("core"));graph.put("entropy",List.of("core"));graph.put("evaluation",List.of("core"));graph.put("experiment",List.of("evaluation","core","acoustics","spectral","harmony","math","pattern","entropy"));
        graph.put("lab",List.of("experiment","evaluation","core","acoustics","spectral","harmony","math","pattern","entropy"));
        for(var entry:graph.entrySet()){
            String m=entry.getKey(); Path dest=modules.resolve(m);Files.createDirectories(dest);
            List<String> options=new ArrayList<>(release?List.of("--release","17"):List.of("-source","17","-target","17"));
            options.addAll(List.of("-encoding","UTF-8","-Xlint:all,-options","-Werror","-d",dest.toString()));
            if(!entry.getValue().isEmpty())options.addAll(List.of("-classpath",entry.getValue().stream().map(d->modules.resolve(d).toString()).collect(Collectors.joining(File.pathSeparator))));
            var src=root.resolve("orama-sound-"+m+"/src/main/java");
            try(var paths=Files.walk(src)){options.addAll(paths.filter(p->p.toString().endsWith(".java")).map(Path::toString).sorted().toList());}
            if(m.equals("experiment")) options.add(root.resolve("orama-sound-experiment/src/test/java/com/ivorama/sound/experiment/ValidationSuite.java").toString());
            if(m.equals("lab")) options.add(root.resolve("orama-sound-lab/src/test/java/com/ivorama/sound/lab/LabValidation.java").toString());
            if(m.equals("lab")) options.add(root.resolve("orama-sound-lab/src/test/java/com/ivorama/sound/lab/ResearchValidation.java").toString());
            int status=compiler.run(null,System.out,System.err,options.toArray(String[]::new));if(status!=0)System.exit(status);
            try(var paths=Files.walk(dest)){for(Path p:paths.filter(Files::isRegularFile).toList()){
                Path q=output.resolve(dest.relativize(p));Files.createDirectories(q.getParent());Files.copy(p,q);
            }}
            System.out.println("Compiled module "+m);
        }
        System.out.println("Offline compilation successful: Java 17 bytecode target, 10 separate modules");
    }
}
