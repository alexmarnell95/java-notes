package features.properties.examples;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Save Properties to a file and load them back, using UTF-8 Writer/Reader.
 */
public final class StorePropertiesExample {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("settings", ".properties");
        Properties props = new Properties();
        props.setProperty("theme", "dark");
        props.setProperty("font.size", "14");

        try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            props.store(out, "user settings");
        }
        Properties loaded = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            loaded.load(in);
        }
        System.out.println(loaded.getProperty("theme") + " / " + loaded.getProperty("font.size"));
        Files.delete(file);
    }
}
