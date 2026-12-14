package features.io.examples;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Files one-liners for small files: writeString / readString, write / readAllLines, append.
 */
public final class FilesReadWriteExample {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("example", ".txt");
        Files.writeString(file, "first line\n");                              // create/overwrite
        Files.writeString(file, "second line\n", StandardOpenOption.APPEND);  // append
        Files.write(file, List.of("third", "fourth"), StandardOpenOption.APPEND);

        System.out.print(Files.readString(file));                             // whole file as a String
        List<String> lines = Files.readAllLines(file);                        // whole file as lines
        System.out.println(lines.size() + " lines, " + Files.size(file) + " bytes");
        Files.delete(file);
    }
}
