package features.exceptions.examples;

import java.io.IOException;

/**
 * The exception hierarchy:
 *
 *   Throwable
 *   |- Error                    serious JVM problems: don't catch (OutOfMemoryError, StackOverflowError)
 *   `- Exception                CHECKED: the compiler makes callers catch or declare it
 *      |- IOException, InterruptedException, SQLException ...
 *      `- RuntimeException      UNCHECKED: no compiler check
 *         `- NullPointerException, IllegalArgumentException, IllegalStateException ...
 *
 * Checked: something outside your control that a good caller can deal with (a missing file).
 * Unchecked: usually a bug or bad input. Fix the code rather than catching it.
 */
public final class CheckedUncheckedExample {

    static String readConfig(String name) throws IOException {   // checked: must be declared here...
        throw new IOException("can't read " + name);
    }

    static int percentage(int value) {                           // unchecked: no "throws" needed
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException("not a percentage: " + value);
        }
        return value;
    }

    public static void main(String[] args) {
        // readConfig("app.conf");                               <- compile error: unreported exception IOException
        try {
            readConfig("app.conf");                              // ...and caught (or declared again) here
        } catch (IOException e) {
            System.out.println("checked:   " + e.getMessage());  // checked:   can't read app.conf
        }

        System.out.println(percentage(50));                      // 50: no try needed
        try {
            percentage(150);                                     // compiles without a try too, and would crash
        } catch (IllegalArgumentException e) {
            System.out.println("unchecked: " + e.getMessage());  // unchecked: not a percentage: 150
        }
    }
}
