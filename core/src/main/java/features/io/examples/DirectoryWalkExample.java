package features.io.examples;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Files.list (one level) and Files.walk (all levels). Both must be closed.
 *
 * Files.size and friends throw IOException, a checked exception, which lambdas in a stream can't throw. Put
 * the call in a helper that wraps it in UncheckedIOException.
 */
public final class DirectoryWalkExample {

    static long lineCount(Path file) {
        try {
            return Files.readAllLines(file).size();
        } catch (IOException e) {
            throw new UncheckedIOException(e);               // unchecked, and keeps the cause
        }
    }

    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("example");
        Files.createDirectories(root.resolve("sub/deep"));
        Files.writeString(root.resolve("a.log"), "1\n2\n");
        Files.writeString(root.resolve("sub/b.log"), "1\n");
        Files.writeString(root.resolve("sub/deep/c.tmp"), "x");

        try (Stream<Path> children = Files.list(root)) {
            System.out.println("list: " + children.count() + " entries");   // list: 2 entries (a.log and sub)
        }
        try (Stream<Path> all = Files.walk(root)) {
            List<String> logs = all
                    .filter(Files::isRegularFile)                           // walk returns directories too
                    .filter(f -> f.toString().endsWith(".log"))             // Path.endsWith compares whole names
                    .map(f -> f.getFileName().toString())
                    .sorted()
                    .toList();
            System.out.println(logs);                                       // [a.log, b.log]
        }
        try (Stream<Path> all = Files.walk(root)) {
            System.out.println(all.filter(f -> f.toString().endsWith(".log"))
                    .mapToLong(DirectoryWalkExample::lineCount).sum());     // 3
        }

        // Delete the tree. A directory must be empty first, so go deepest first: a parent's path always sorts
        // before its children's, so reverse order puts the children first.
        try (Stream<Path> all = Files.walk(root)) {
            for (Path path : all.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
        System.out.println(Files.exists(root));                             // false
    }
}
