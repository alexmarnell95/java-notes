package features.properties.examples;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Load a .properties file from the classpath (src/main/resources) and read values with defaults.
 *
 * Why the classpath, not a file path? The file is packed inside the jar, so it's found wherever the program
 * is run from. A path such as src/main/resources/app.properties only works from the project folder.
 *
 * A leading / means "from the root of the classpath"; without it, the path is relative to the class's package.
 * A missing resource gives null, not an exception, so check for it.
 */
public final class LoadPropertiesExample {

    static Properties load(String resource) {
        try (InputStream in = LoadPropertiesExample.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("not on the classpath: " + resource);
            }
            Properties props = new Properties();
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8)); // a Reader, so the encoding is ours to choose
            return props;
        } catch (IOException e) {
            throw new UncheckedIOException("can't read " + resource, e);
        }
    }

    public static void main(String[] args) {
        Properties props = load("/features/properties/app.properties");
        String host = props.getProperty("db.host");
        int port = Integer.parseInt(props.getProperty("db.port", "80"));   // values are Strings: convert them
        String missing = props.getProperty("not.there", "default-value");
        System.out.println(host + " : " + port + " : " + missing);         // localhost : 5432 : default-value
        try {
            load("/nope.properties");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());                            // not on the classpath: /nope.properties
        }
    }
}
