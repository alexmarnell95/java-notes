package features.properties.questions.answers;

import java.io.IOException;
import java.io.StringReader;
import java.util.Properties;
import java.util.TreeSet;

/**
 * Q1: The .properties format.
 *
 * - key=value, key: value or key value. Whitespace around the separator is ignored.
 * - Lines starting with # or ! are comments.
 * - A backslash at the end of a line continues the value on the next line, and the next line's leading
 *   whitespace is dropped.
 * - Backslash is an ESCAPE character, so a Windows path needs \\ (or use forward slashes).
 * - Everything is a String: there are no types.
 *
 * Remember:
 * - getProperty(key) returns null if the key is missing. getProperty(key, default) returns the default.
 * - Properties extends Hashtable<Object, Object>, but only use getProperty and setProperty. put() lets
 *   in non-String values, which then break store().
 * - stringPropertyNames() gives the keys as Strings.
 */
public final class Q1 {

    static final String TEXT = """
            # comment
            name = Alice
            ! also a comment
            path=C:\\\\temp
            long.value=first part \\
                       second part
            empty=
            """;

    public static void main(String[] args) throws IOException {
        Properties props = new Properties();
        props.load(new StringReader(TEXT));

        for (String key : new TreeSet<>(props.stringPropertyNames())) {
            System.out.println(key + " -> [" + props.getProperty(key) + "]");
        }
        System.out.println("missing:      " + props.getProperty("missing"));
        System.out.println("with default: " + props.getProperty("missing", "fallback"));
    }
}
