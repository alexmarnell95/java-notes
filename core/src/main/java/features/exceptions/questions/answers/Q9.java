package features.exceptions.questions.answers;

import java.util.Properties;

/**
 * Q9: Fixing bad exception handling.
 *
 * What's wrong with the original:
 * 1. catch (Exception e) is too broad. It also hides bugs (e.g. a NullPointerException if config itself
 *    is null).
 * 2. e.printStackTrace() goes to stderr, bypasses the logging framework, and then carries on as if
 *    nothing happened.
 * 3. return null pushes the problem onto every caller, who must remember to check for null or crash
 *    later with an NPE far from the real cause.
 * 4. The two real failure cases are handled the same way, with no message: the property is missing,
 *    or it isn't a number.
 * 5. Returning Integer rather than int forces boxing and allows null.
 *
 * Remember:
 * - Catch only what you can handle. Otherwise let it propagate (or wrap it with context, Q6).
 * - Don't swallow exceptions. Handle them, rethrow them, or wrap them, and log them ONCE at the level
 *   that handles them.
 * - Fail with a clear message that says WHAT was wrong and WHICH value caused it.
 * - Rather than returning null, return a sensible default (if one exists), an Optional, or throw.
 */
public final class Q9 {

    static int readPort(Properties config) {
        String value = config.getProperty("port");
        if (value == null) {
            throw new IllegalStateException("missing required property 'port'");
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("property 'port' must be a number, was '" + value + "'", e);
        }
    }

    public static void main(String[] args) {
        Properties good = new Properties();
        good.setProperty("port", "8080");
        System.out.println(readPort(good));

        Properties bad = new Properties();
        bad.setProperty("port", "eighty");
        try {
            readPort(bad);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}
