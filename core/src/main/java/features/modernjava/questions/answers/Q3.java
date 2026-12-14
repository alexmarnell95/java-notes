package features.modernjava.questions.answers;

/**
 * Q3: Text blocks.
 *
 * A text block starts with """ followed by a NEW LINE, and ends with """. The common leading whitespace
 * is removed. It's measured from the least-indented line, and the closing """ counts as a line.
 *
 * Remember:
 * - Indentation: everything is shifted left by the indentation of the least-indented line (including
 *   the closing """). Move the closing """ left to keep some indentation in the result.
 * - Trailing newline: if the closing """ is on its own line, the string ends with \n. Put the """
 *   straight after the last line's text to avoid it, or end the line with \ to join lines.
 * - Escapes still work (\n, \t), but double quotes don't need escaping. \s keeps a trailing space.
 * - "...".formatted(args) is String.format as an instance method, which is handy with text blocks.
 */
public final class Q3 {

    public static void main(String[] args) {
        String json = """
                {
                  "name": "%s",
                  "active": true
                }""".formatted("Alice");   // closing """ on the same line, so no trailing \n
        System.out.println(json);

        String sql = """
                SELECT id, name
                FROM users
                WHERE active = true
                """;                       // ends with \n
        System.out.print(sql);

        String oneLine = """
                this is all \
                one line""";
        System.out.println(oneLine);
    }
}
