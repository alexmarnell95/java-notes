package features.io.questions.answers;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/**
 * Q1: Byte streams vs character streams.
 *
 * BYTE streams (InputStream, OutputStream) move raw bytes: images, zip files, network packets,
 * serialised data.
 * CHARACTER streams (Reader, Writer) move text as chars. They convert bytes to and from characters
 * using a CHARSET (e.g. UTF-8).
 * The bridge between them is InputStreamReader / OutputStreamWriter: they wrap a byte stream and
 * decode/encode it with a charset.
 *
 * java.nio.file.Files (Java 7+) is the modern entry point. It has one-liners for common tasks
 * (readString, write, lines, copy, walk) and factory methods that return the classic streams and
 * readers (newBufferedReader, newInputStream...). Prefer Files and Path over java.io.File.
 *
 * Remember:
 * - Text: Reader/Writer, and ALWAYS specify a charset. Binary: InputStream/OutputStream.
 * - Streams are layered DECORATORS: new BufferedReader(new InputStreamReader(socketStream, UTF_8)).
 * - Always close them: try-with-resources (exceptions Q4).
 */
public final class Q1 {

    public static void main(String[] args) throws IOException {
        byte[] bytes = "héllo".getBytes(StandardCharsets.UTF_8);
        System.out.println("bytes: " + bytes.length + " (the accented e takes 2 bytes in UTF-8)");

        try (InputStream in = new ByteArrayInputStream(bytes);
             Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) { // byte -> char bridge
            int chars = 0;
            while (reader.read() != -1) {
                chars++;
            }
            System.out.println("chars: " + chars);
        }
    }
}
