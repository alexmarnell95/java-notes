package features.modernjava.examples;

/**
 * Text blocks: multi-line strings, with no \n or \" needed.
 *
 * Indentation: Java finds the least-indented line (INCLUDING the closing """) and removes that much from
 * every line. So move the closing """ left to keep some indentation.
 * Trailing newline: there's one if """ is on its own line. To avoid it, put """ at the end of the last line.
 * A \ at the end of a line joins it to the next.
 */
public final class TextBlockExample {

    public static void main(String[] args) {
        String html = """
                <ul class="menu">
                  <li>%s</li>
                  <li>%d items</li>
                </ul>
                """.formatted("Soup", 3);                // fills in %s (anything) and %d (whole numbers)
        System.out.print(html);                          // print, not println: it already ends with a newline

        String noNewline = """
                one
                two""";
        System.out.println(noNewline.endsWith("two"));   // true

        String indented = """
                kept
            """;                                         // closing """ is 4 to the left, so 4 spaces are kept
        System.out.print(indented.replace(' ', '.'));    // ....kept

        String joined = """
                a very long \
                sentence""";
        System.out.println(joined);                      // a very long sentence
    }
}
