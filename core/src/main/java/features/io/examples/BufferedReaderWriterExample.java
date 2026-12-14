package features.io.examples;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * BufferedWriter / BufferedReader: stream a file line by line, so any size works.
 */
public final class BufferedReaderWriterExample {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("example", ".txt");

        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("alpha");
            writer.newLine();
            writer.write("beta");
            writer.newLine();
        } // close() flushes the buffer

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {        // null = end of file
                System.out.println("read: " + line);
            }
        }
        Files.delete(file);
    }
}
