package features.properties.examples;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Save Properties to a file and load them back.
 *
 *   store(OutputStream) / load(InputStream)   ISO-8859-1: other characters are written as escapes, a backslash, u and
 *                                             four hex digits. é becomes 00E9
 *   store(Writer) / load(Reader)              your encoding: with UTF-8, the characters are written as they are
 *
 * Use the same pair both ways: load(InputStream) on a UTF-8 file gives wrong characters. Loading escapes works
 * with either. Properties is a hash table, so don't rely on the order of the keys. store() also writes the
 * date as a comment.
 */
public final class StorePropertiesExample {

    public static void main(String[] args) throws IOException {
        Properties props = new Properties();
        props.setProperty("dish", "crème");

        Path asBytes = Files.createTempFile("settings", ".properties");
        try (OutputStream out = Files.newOutputStream(asBytes)) {
            props.store(out, "menu");
        }
        System.out.println(dishLine(asBytes));                      // dish=cr\u00E8me: escaped

        Path asText = Files.createTempFile("settings", ".properties");
        try (Writer out = Files.newBufferedWriter(asText, StandardCharsets.UTF_8)) {
            props.store(out, "menu");
        }
        System.out.println(dishLine(asText).equals("dish=crème"));  // true: written as it is

        Properties loaded = new Properties();
        try (Reader in = Files.newBufferedReader(asText, StandardCharsets.UTF_8)) {
            loaded.load(in);
        }
        System.out.println(loaded.equals(props));                   // true: survived the round trip

        Properties wrong = new Properties();
        try (InputStream in = Files.newInputStream(asText)) {       // reads the UTF-8 bytes as ISO-8859-1
            wrong.load(in);
        }
        System.out.println(wrong.equals(props));                    // false
        Files.delete(asBytes);
        Files.delete(asText);
    }

    private static String dishLine(Path file) throws IOException {
        return Files.readAllLines(file).stream().filter(l -> l.startsWith("dish")).findFirst().orElseThrow();
    }
}
