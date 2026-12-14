package features.exceptions.examples;

/**
 * Several catch blocks (most specific first), and multi-catch with | for exceptions handled the same way.
 */
public final class MultiCatchExample {

    static void handle(String input) {
        try {
            Object value = input.isEmpty() ? null : Integer.parseInt(input);
            System.out.println("Parsed " + value.toString());
        } catch (NumberFormatException e) {             // specific first
            System.out.println("Not a number: " + input);
        } catch (NullPointerException | IllegalStateException e) { // multi-catch
            System.out.println("Nothing to parse (" + e.getClass().getSimpleName() + ")");
        }
    }

    public static void main(String[] args) {
        handle("42");
        handle("abc");
        handle("");
    }
}
