package features.io.examples;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Files.list (one level) and Files.walk (all levels). Both must be closed.
 */
public final class DirectoryWalkExample {

    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("example");
        Files.createDirectories(root.resolve("sub"));
        Files.writeString(root.resolve("a.txt"), "a");
        Files.writeString(root.resolve("sub/b.txt"), "b");

        try (Stream<Path> children = Files.list(root)) {
            System.out.println("list: " + children.count() + " entries");      // a.txt, sub
        }
        try (Stream<Path> all = Files.walk(root)) {
            all.filter(Files::isRegularFile).forEach(f -> System.out.println("walk: " + root.relativize(f)));
        }
        try (Stream<Path> all = Files.walk(root)) {
            for (Path path : all.sorted(Comparator.reverseOrder()).toList()) { // deepest first
                Files.delete(path);
            }
        }
    }
}
