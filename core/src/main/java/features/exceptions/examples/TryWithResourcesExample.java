package features.exceptions.examples;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

/**
 * try-with-resources: anything AutoCloseable declared in try (...) is closed automatically, in REVERSE
 * order, even if the body throws. They're closed before any catch or finally block runs.
 */
public final class TryWithResourcesExample {

    /** Your own resource: implement AutoCloseable. close() here doesn't declare "throws Exception". */
    static final class Door implements AutoCloseable {
        private final String name;

        Door(String name) {
            this.name = name;
            System.out.println("open " + name);
        }

        @Override
        public void close() {
            System.out.println("close " + name);
        }
    }

    public static void main(String[] args) throws IOException {
        try (BufferedReader reader = new BufferedReader(new StringReader("line one\nline two"))) {
            System.out.println(reader.readLine());           // line one
        } // reader.close() is called here automatically

        try (Door _ = new Door("front");                      // _ = we never use the variable
             Door _ = new Door("back")) {                 // several resources: separate them with ;
            throw new IllegalStateException("fire alarm");
        } catch (IllegalStateException e) {
            System.out.println("caught " + e.getMessage());
        }
        // open front, open back, close back, close front, caught fire alarm
    }
}
