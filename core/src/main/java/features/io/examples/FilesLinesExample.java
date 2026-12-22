package features.io.examples;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Files.lines: a lazy stream of lines. Close it (try-with-resources), because it holds the file open until
 * you do. A stream from a List has nothing to close. On Windows, an unclosed one also stops you deleting
 * the file.
 */
public final class FilesLinesExample {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("example", ".txt");
        Files.write(file, List.of("GET /home", "POST /login", "GET /about", "GET /home"));

        try (Stream<String> lines = Files.lines(file)) {
            System.out.println(lines.filter(l -> l.startsWith("POST")).count()); // 1
        }
        try (Stream<String> lines = Files.lines(file)) {        // a stream is used once, so open it again
            List<String> pages = lines
                    .filter(l -> l.startsWith("GET "))
                    .map(l -> l.substring("GET ".length()))     // the rest of the line
                    .distinct()
                    .sorted()
                    .toList();
            System.out.println(pages);                          // [/about, /home]
        }
        Files.delete(file);
    }
}
