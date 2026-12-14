package features.exceptions.examples;

/**
 * Exception chaining: wrap a low-level exception in a higher-level one, and keep the original as the cause.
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
            System.out.println(e.getMessage());
            System.out.println("caused by: " + e.getCause());
        }
    }
}
