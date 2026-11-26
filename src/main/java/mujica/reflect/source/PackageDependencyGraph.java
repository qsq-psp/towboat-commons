package mujica.reflect.source;

import mujica.ds.i32.S32;
import mujica.reflect.modifier.CodeHistory;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.regex.Pattern;

@CodeHistory(date = "2026/9/29")
public class PackageDependencyGraph {

    private static final Logger LOGGER = LoggerFactory.getLogger(PackageDependencyGraph.class);

    static final Pattern PACKAGE_OR_IMPORT_PATTERN = Pattern.compile("\\s*(package|import)\\s+([0-9A-Za-z_.]+)\\s*;\\s*");

    public static void main(String[] args) {
        final PackageDependencyGraph graph = new PackageDependencyGraph();
        graph.scanSourceRoot("D:\\Java\\CRYCHIC\\src\\main\\java");
        graph.scanSourceRoot("D:\\Java\\CRYCHIC\\src\\test\\java");
    }

    final HashMap<String, HashMap<String, S32>> map = new HashMap<>();

    PackageDependencyGraph() {
        super();
    }

    void scanSourceRoot(@NotNull String startPathString) {
        final Path startPath = Path.of(startPathString);
        try {
            Files.walk(startPath)
                    .filter(path -> path.toString().toLowerCase().endsWith(".java"))
                    .forEach(path -> readSource(startPath, path));
        } catch (IOException e) {
            LOGGER.error("", e);
        }
    }

    void readSource(@NotNull Path startPath, @NotNull Path sourcePath) {
        try {
            Files.lines(sourcePath).forEach(line -> {
                //
            });
        } catch (Exception e) {
            LOGGER.error("{}", sourcePath, e);
        }
    }
}
