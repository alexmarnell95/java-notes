package features.io.questions.answers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Q7: Character encodings.
 *
 * In UTF-8, é is 2 bytes, – (en dash) is 3 and € is 3. ISO-8859-1 maps every single byte to its own
 * character, so it reads each of those multi-byte sequences as 2-3 wrong characters. The result is
 * garbled text known as "mojibake" (e.g. "cafÃ©").
 *
 * Avoid it by stating the charset EXPLICITLY on both sides, and using the same one, almost always UTF-8.
 *
 * Remember:
 * - Bytes have no meaning as text until you pick a charset. Always pass one (StandardCharsets.UTF_8).
 * - Since Java 18 the default charset is UTF-8 on every platform. Before that it depended on the OS
 *   (e.g. Windows-1252), which caused "works on my machine" bugs.
 * - String.length() counts UTF-16 chars, not bytes. getBytes(UTF_8).length gives the byte count.
 */
public final class Q7 {

    public static void main(String[] args) throws IOException {
        String text = "café – 10€";        // "café – 10€" written with escapes, to be safe
        Path file = Files.createTempFile("io-q7", ".txt");
        try {
            Files.writeString(file, text, StandardCharsets.UTF_8);
            System.out.println("chars: " + text.length() + ", bytes in UTF-8: " + Files.size(file));

            String wrong = Files.readString(file, StandardCharsets.ISO_8859_1);
            String right = Files.readString(file, StandardCharsets.UTF_8);
            System.out.println("read as ISO-8859-1 has " + wrong.length() + " chars (garbled)");
            System.out.println("read as UTF-8 matches: " + right.equals(text));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
