package features.properties.questions.answers;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Q5: Saving properties, and encodings.
 *
 * - load(InputStream) and store(OutputStream) use ISO-8859-1 (Latin-1), and write any other character as
 *   a \\uXXXX escape. That's why old properties files are full of \u00fc and similar.
 * - load(Reader) and store(Writer) use whatever charset the Reader/Writer has. With UTF-8, "Zürich" is
 *   stored as-is.
 * - store() adds a comment line and a timestamp line at the top, and writes keys in NO particular order
 *   (Properties is a Hashtable), so diffs between saves can be noisy.
 *
 * Remember:
 * - Load with Files.newBufferedReader(path, UTF_8) or new InputStreamReader(in, UTF_8). Don't pass a raw
 *   InputStream, or non-ASCII text is garbled.
 * - ResourceBundle (Q8) has read .properties files as UTF-8 since Java 9.
 * - If you need ordered or commented output, write the file yourself, or use YAML/TOML with a library.
 */
public final class Q5 {

    public static void main(String[] args) throws IOException {
        Properties props = new Properties();
        props.setProperty("city", "Z\u00fcrich");
        props.setProperty("country", "CH");

        Path latin1 = Files.createTempFile("latin1", ".properties");
        Path utf8 = Files.createTempFile("utf8", ".properties");
        try {
            try (var out = Files.newOutputStream(latin1)) {
                props.store(out, "saved with an OutputStream");
            }
            try (Writer out = Files.newBufferedWriter(utf8, StandardCharsets.UTF_8)) {
                props.store(out, "saved with a UTF-8 Writer");
            }
            System.out.println("OutputStream version contains \\u00FC escape: "
                    + Files.readString(latin1, StandardCharsets.ISO_8859_1).contains("\\u00FC"));
            System.out.println("Writer version contains the real character: "
                    + Files.readString(utf8, StandardCharsets.UTF_8).contains("\u00fc"));

            Properties back = new Properties();
            try (Reader in = Files.newBufferedReader(utf8, StandardCharsets.UTF_8)) {
                back.load(in);
            }
            System.out.println("round trip ok: " + back.getProperty("city").equals("Z\u00fcrich"));

            Properties wrong = new Properties();
            try (InputStream in = Files.newInputStream(utf8)) {
                wrong.load(in);                                 // reads UTF-8 bytes as Latin-1
            }
            System.out.println("UTF-8 file read via InputStream ok: " + wrong.getProperty("city").equals("Z\u00fcrich"));
        } finally {
            Files.deleteIfExists(latin1);
            Files.deleteIfExists(utf8);
        }
    }
}
