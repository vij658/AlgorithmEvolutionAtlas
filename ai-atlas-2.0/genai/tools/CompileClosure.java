// V1 · 2026-12-23 00:40 CST
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

/**
 * Compiles many small source sets in one JVM, each on its own, with nothing else on the classpath.
 * The job file has one line per set, fields split by a tab: name, output folder, empty folder, source files.
 * Prints one line per set: "OK name" or "FAIL name first-error" (also split by a tab). Run by tools/genjava.py:
 * java tools/CompileClosure.java jobs.txt
 */
public class CompileClosure {
    public static void main(String[] args) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        try (StandardJavaFileManager files = compiler.getStandardFileManager(null, Locale.ROOT, StandardCharsets.UTF_8)) {
            for (String line : Files.readAllLines(Paths.get(args[0]), StandardCharsets.UTF_8)) {
                String[] p = line.split("\t");
                List<File> sources = new ArrayList<>();
                for (int i = 3; i < p.length; i++) {
                    sources.add(new File(p[i]));
                }
                DiagnosticCollector<JavaFileObject> problems = new DiagnosticCollector<>();
                List<String> options = Arrays.asList("--release", "11", "-d", p[1], "-classpath", p[2], "-sourcepath", p[2],
                        "-proc:none", "-implicit:none", "-Xlint:none", "-encoding", "UTF-8");
                boolean ok = compiler.getTask(null, files, problems, options, null,
                        files.getJavaFileObjectsFromFiles(sources)).call();
                if (ok) {
                    System.out.println("OK\t" + p[0]);
                } else {
                    String why = "unknown error";
                    for (Diagnostic<? extends JavaFileObject> d : problems.getDiagnostics()) {
                        if (d.getKind() == Diagnostic.Kind.ERROR) {
                            String file = d.getSource() == null ? "" : new File(d.getSource().toUri().getPath()).getName()
                                    + ":" + d.getLineNumber() + " ";
                            why = file + d.getMessage(Locale.ROOT).replaceAll("\\s+", " ");
                            break;
                        }
                    }
                    System.out.println("FAIL\t" + p[0] + "\t" + why);
                }
            }
        }
    }
}
