package features.io.questions.answers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Q2: Reading and writing whole files.
 *
 * readString, readAllLines and readAllBytes load the ENTIRE file into memory. They're fine for small
 * files (config, test data), but a 2 GB file would need about 2 GB+ of heap, and readString would also
 * hit the maximum String size. For big files, stream them: BufferedReader (Q3) or Files.lines (Q4).
 *
 * Remember:
 * - Files.writeString / readString (Java 11+) and Files.write / readAllLines: one line each, and they
 *   open and close the file for you.
 * - The default charset for these Files methods is UTF-8. Being explicit costs nothing.
 * - OpenOptions: CREATE, APPEND, TRUNCATE_EXISTING, CREATE_NEW (fails if the file exists). The default
 *   for write is CREATE + TRUNCATE_EXISTING + WRITE: it OVERWRITES.
 */
public final class Q2 {

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("io-q2");
        Path note = dir.resolve("note.txt");
        Path list = dir.resolve("list.txt");
        try {
            Files.writeString(note, "Hello, file!", StandardCharsets.UTF_8);
            System.out.println(Files.readString(note));

            Files.write(list, List.of("one", "two", "three"));
            Files.writeString(list, "four" + System.lineSeparator(), StandardOpenOption.APPEND);
            System.out.println(Files.readAllLines(list));    // [one, two, three, four]
        } finally {
            Files.deleteIfExists(note);
            Files.deleteIfExists(list);
            Files.deleteIfExists(dir);
        }
    }
}
