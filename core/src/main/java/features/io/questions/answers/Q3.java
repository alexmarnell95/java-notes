package features.io.questions.answers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Q3: BufferedReader and BufferedWriter.
 *
 * Buffering: each read or write on an unbuffered stream can be a separate system call, which is slow.
 * A buffer collects data in memory (8 KB by default) and moves it in large chunks: far fewer system
 * calls, and often 10-100x faster for small reads and writes.
 *
 * If you forget to close (or flush) a writer, the last chunk is still sitting in the buffer and never
 * reaches the file, so data is lost. The file handle also leaks until the GC happens to clean it up,
 * which may be never.
 *
 * Remember:
 * - Files.newBufferedReader / newBufferedWriter give you buffered, charset-aware streams in one call.
 * - readLine() returns null at the end of the file, and strips the line terminator.
 * - newLine() writes the platform's line separator.
 * - try-with-resources closes the writer, which flushes the buffer first.
 */
public final class Q3 {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("io-q3", ".txt");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                for (int i = 1; i <= 1_000; i++) {
                    writer.write("line number " + i);
                    writer.newLine();
                }
            } // flushed and closed here

            int lines = 0;
            int words = 0;
            try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines++;
                    words += line.split("\\s+").length;
                }
            }
            System.out.println(lines + " lines, " + words + " words"); // 1000 lines, 3000 words
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
