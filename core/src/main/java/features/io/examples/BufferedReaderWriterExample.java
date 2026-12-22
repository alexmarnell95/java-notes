package features.io.examples;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * BufferedWriter / BufferedReader: stream a file line by line, so any size works.
 *
 * Buffering matters because each trip to the operating system is slow: a buffer collects about 8,000
 * characters and moves them in one go. If you forget to close (or flush) a writer, whatever is still in the
 * buffer never reaches the file, and the file stays open. try-with-resources takes care of both.
 */
public final class BufferedReaderWriterExample {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("example", ".txt");

        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (int i = 1; i <= 3; i++) {
                writer.write("row " + i + " has data");
                writer.newLine();
            }
        } // close() flushes the buffer

        int lineNumber = 0;
        int letters = 0;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {        // null = end of file
                lineNumber++;
                for (String word : line.trim().split("\\s+")) { // \\s+ = one or more spaces or tabs
                    letters += word.length();
                }
            }
        }
        System.out.println(lineNumber + " lines, " + letters + " characters"); // 3 lines, 33 characters
        Files.delete(file);
    }
}
