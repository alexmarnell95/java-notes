package features.io.examples;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Files.lines: a lazy stream of lines. Close it (try-with-resources), because it holds the file open.
 */
public final class FilesLinesExample {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("example", ".txt");
        Files.write(file, List.of("apple", "banana", "avocado"));

        try (Stream<String> lines = Files.lines(file)) {
            List<String> aWords = lines.filter(l -> l.startsWith("a")).toList();
            System.out.println(aWords);                         // [apple, avocado]
        }
        Files.delete(file);
    }
}
