package features.io.questions.answers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Q4: Files.lines.
 *
 * Files.lines reads LAZILY, one line at a time, so it works for huge files. But the stream holds an OPEN
 * FILE underneath it. list.stream() has nothing to release, while Files.lines does, so it must be closed:
 * put it in try-with-resources. Forgetting leaks a file handle, and on Windows it also stops the file
 * from being deleted.
 *
 * Remember:
 * - try (Stream<String> lines = Files.lines(path)) { ... }. The same applies to Files.list, Files.walk
 *   and Files.find.
 * - The stream can only be used once. Open it again for a second pass.
 * - A badly encoded line causes an UncheckedIOException partway through the stream.
 */
public final class Q4 {

    public static void main(String[] args) throws IOException {
        Path log = Files.createTempFile("io-q4", ".log");
        try {
            Files.write(log, List.of(
                    "10:00 INFO  started",
                    "10:01 ERROR disk full",
                    "10:02 WARN  slow request",
                    "10:03 ERROR disk full",
                    "10:04 ERROR timeout"));

            try (Stream<String> lines = Files.lines(log)) {
                System.out.println("errors: " + lines.filter(l -> l.contains("ERROR")).count());
            }
            try (Stream<String> lines = Files.lines(log)) {           // new stream for a second pass
                List<String> messages = lines.filter(l -> l.contains("ERROR"))
                        .map(l -> l.substring(l.indexOf("ERROR") + 6))
                        .distinct()
                        .toList();
                System.out.println("distinct: " + messages);
            }
        } finally {
            Files.deleteIfExists(log);
        }
    }
}
