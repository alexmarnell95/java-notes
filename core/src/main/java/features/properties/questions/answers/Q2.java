package features.properties.questions.answers;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Q2: Loading from the classpath.
 *
 * A classpath resource travels WITH the application (inside the jar), so it works wherever the app runs.
 * A file path only works if that file exists on that machine, relative to whatever the working
 * directory happens to be.
 *
 * If the resource is missing, getResourceAsStream returns NULL (it doesn't throw). Check for it, or
 * load(null) throws a NullPointerException with an unhelpful message.
 *
 * Remember:
 * - Class.getResourceAsStream("/a/b.properties") with a leading slash = from the classpath root.
 *   Without the slash = relative to that class's package.
 * - ClassLoader.getResourceAsStream("a/b.properties") is always from the root, with no leading slash.
 * - In Gradle and Maven, resources go in src/main/resources, and are copied next to the compiled classes.
 * - Load it with a UTF-8 Reader (Q5).
 */
public final class Q2 {

    static Properties loadFromClasspath(String resource) {
        try (InputStream in = Q2.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("resource not found on classpath: " + resource);
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                Properties props = new Properties();
                props.load(reader);
                return props;
            }
        } catch (IOException e) {
            throw new IllegalStateException("could not read " + resource, e);
        }
    }

    public static void main(String[] args) {
        Properties props = loadFromClasspath("/features/properties/app.properties");
        System.out.println(props.getProperty("app.name") + " on port " + props.getProperty("server.port"));
        System.out.println("greeting: " + props.getProperty("greeting")); // continued line joined up

        try {
            loadFromClasspath("/does/not/exist.properties");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}
