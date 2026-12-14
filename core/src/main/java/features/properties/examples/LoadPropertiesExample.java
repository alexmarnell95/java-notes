package features.properties.examples;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Load a .properties file from the classpath (src/main/resources) and read values with defaults.
 */
public final class LoadPropertiesExample {

    public static void main(String[] args) throws IOException {
        Properties props = new Properties();
        try (InputStream in = LoadPropertiesExample.class.getResourceAsStream("/features/properties/app.properties")) {
            if (in == null) {
                throw new IllegalStateException("app.properties not found on classpath");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                props.load(reader);
            }
        }
        String name = props.getProperty("app.name");
        int port = Integer.parseInt(props.getProperty("server.port", "80"));
        String missing = props.getProperty("not.there", "default-value");
        System.out.println(name + " : " + port + " : " + missing);
    }
}
