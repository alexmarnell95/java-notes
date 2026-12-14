package features.exceptions.questions.answers;

/**
 * Q2: try / catch / finally.
 *
 * Remember:
 * - finally runs whether the try block completes normally, returns early or throws. (It only doesn't
 *   run if the JVM itself stops, e.g. System.exit().)
 * - Use finally for clean-up. For anything AutoCloseable, prefer try-with-resources (Q4).
 * - Catch the most specific exception you can handle (NumberFormatException here), not Exception.
 * - Integer.parseInt throws NumberFormatException, which is unchecked, for bad text, including null.
 */
public final class Q2 {

    static int parseOrDefault(String text, int defaultValue) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return defaultValue;
        } finally {
            System.out.println("  finally ran for \"" + text + "\""); // runs even after the return above
        }
    }

    public static void main(String[] args) {
        System.out.println(parseOrDefault("42", 0));  // 42
        System.out.println(parseOrDefault("abc", 0)); // 0
    }
}
