package features.properties.examples;

import java.io.IOException;
import java.io.StringReader;
import java.util.Properties;
import java.util.TreeSet;

/**
 * The .properties format: one key=value per line. Everything is a String.
 * - Comments start with # or !
 * - = or : separates the key and value, and spaces around it are ignored (trailing spaces are NOT)
 * - \ at the end of a line continues it; the next line's leading spaces are dropped
 * - \ is also the escape character, so a real backslash is \\
 *
 * getProperty(key) returns null if it's missing; getProperty(key, default) returns the default. A key with
 * nothing after the = isn't missing: its value is "".
 */
public final class PropertiesFormatExample {

    public static void main(String[] args) throws IOException {
        String text = """
                # who
                user : bob
                folder=D:\\\\music
                colours=red, \\
                        blue
                nickname=
                """;                                               // in Java source, each \ is written \\
        Properties props = new Properties();
        props.load(new StringReader(text));

        for (String key : new TreeSet<>(props.stringPropertyNames())) { // no order of its own, so sort the keys
            System.out.println(key + " = <" + props.getProperty(key) + ">");
        }
        // colours = <red, blue>
        // folder = <D:\music>
        // nickname = <>
        // user = <bob>
        System.out.println(props.getProperty("age"));              // null
        System.out.println(props.getProperty("age", "unknown"));   // unknown
        System.out.println(props.getProperty("nickname", "none").isEmpty()); // true: present, so no default
    }
}
