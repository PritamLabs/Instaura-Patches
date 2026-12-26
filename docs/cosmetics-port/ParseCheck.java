import java.util.*;
import javax.tools.*;
import com.sun.source.util.JavacTask;
public class ParseCheck {
  public static void main(String... paths) throws Exception {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    try (StandardJavaFileManager manager = compiler.getStandardFileManager(diagnostics,null,null)) {
      JavacTask task = (JavacTask)compiler.getTask(null,manager,diagnostics,
        List.of("-proc:none","-source","11","-target","11"),null,manager.getJavaFileObjectsFromStrings(Arrays.asList(paths)));
      int n=0; for (Object unit:task.parse()) n++;
      boolean failed=false;
      for (var d: diagnostics.getDiagnostics()) {
        if (d.getKind()==Diagnostic.Kind.ERROR) {failed=true;System.err.println(d);}
      }
      if (failed) System.exit(1);
      System.out.println("PASS: Java 11 parse of "+n+" added/changed Java source files (syntax only; no Android type resolution).");
    }
  }
}
