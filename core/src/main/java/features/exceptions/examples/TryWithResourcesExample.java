package features.exceptions.examples;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

/**
 * try-with-resources: anything AutoCloseable declared in try (...) is closed automatically, in reverse
 * order, even if an exception is thrown.
 */
public final class TryWithResourcesExample {

    public static void main(String[] args) throws IOException {
        try (BufferedReader reader = new BufferedReader(new StringReader("line one\nline two"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } // reader.close() is called here automatically
    }
}
