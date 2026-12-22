package features.exceptions.examples;

/**
 * Exception chaining: wrap a low-level exception in a higher-level one, and keep the original as the cause.
 * Callers get an exception that makes sense to them, and the stack trace still shows what really happened,
 * after "Caused by:". Forgetting to pass the cause throws that information away.
 */
public final class ExceptionChainingExample {

    static int loadTimeout(String configValue) {
        try {
            return Integer.parseInt(configValue);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("invalid timeout setting: " + configValue, e); // pass e as the cause
        }
    }

    public static void main(String[] args) {
        try {
            loadTimeout("ten");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());                 // invalid timeout setting: ten
            System.out.println("cause: " + e.getCause());       // cause: java.lang.NumberFormatException: For input string: "ten"
            e.printStackTrace(System.out);                      // look for the "Caused by:" line
        }
    }
}
