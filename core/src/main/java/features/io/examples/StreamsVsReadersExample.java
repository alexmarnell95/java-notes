package features.io.examples;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

/**
 * Bytes or characters?
 *   InputStream / OutputStream   raw BYTES: images, zips, network data, anything not text
 *   Reader / Writer              CHARACTERS: text. Uses an encoding to convert to and from bytes
 *
 * The bridges are InputStreamReader and OutputStreamWriter: they wrap a byte stream, and take the encoding.
 *
 * java.nio.file.Files (Java 7+) is the modern way in: Files.newBufferedReader, newInputStream and so on open
 * a file and give you these same java.io types. Prefer it to FileReader and java.io.File.
 */
public final class StreamsVsReadersExample {

    public static void main(String[] args) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();       // an OutputStream that writes to memory
        try (Writer writer = new OutputStreamWriter(bytes, StandardCharsets.UTF_8)) {
            writer.write("£5");                                          // characters in...
        }                                                                // closing flushes them through
        System.out.println(bytes.size() + " bytes");                     // 3 bytes: ...bytes out (£ takes two)

        try (InputStream in = new ByteArrayInputStream(bytes.toByteArray())) {
            System.out.println(in.read() + " " + in.read() + " " + in.read() + " " + in.read()); // 194 163 53 -1: -1 = end
        }
        try (Reader reader = new InputStreamReader(new ByteArrayInputStream(bytes.toByteArray()), StandardCharsets.UTF_8)) {
            System.out.println((char) reader.read() + "" + (char) reader.read()); // £5
        }
    }
}
