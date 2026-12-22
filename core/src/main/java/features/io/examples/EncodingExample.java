package features.io.examples;

import java.nio.charset.StandardCharsets;

/**
 * An encoding is the rule for turning characters into bytes. Read text with a different one from the one it
 * was written with, and you get the wrong characters ("mojibake"), with no exception.
 *
 *   UTF-8        1 to 4 bytes per character. Handles everything. Use it everywhere
 *   ISO-8859-1   always 1 byte, so only 256 characters. No € or emoji
 *
 * Always name the encoding on both sides: StandardCharsets.UTF_8. (Files methods use UTF-8 by default, and
 * since Java 18 so does most of the JDK.)
 */
public final class EncodingExample {

    public static void main(String[] args) {
        String text = "naïve";
        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        System.out.println(text.length() + " characters, " + utf8.length + " bytes"); // 5 characters, 6 bytes

        String wrong = new String(utf8, StandardCharsets.ISO_8859_1);  // each byte becomes one character
        System.out.println(wrong.length());                            // 6: the two bytes of ï became two characters
        System.out.println(wrong.equals("na\u00c3\u00afve"));          // true: it now reads "naÃ¯ve"
        System.out.println(new String(utf8, StandardCharsets.UTF_8).equals(text)); // true: the same encoding both ways

        byte[] lost = "€".getBytes(StandardCharsets.ISO_8859_1);       // no such character in this encoding
        System.out.println(new String(lost, StandardCharsets.ISO_8859_1)); // ?: gone for good
    }
}
