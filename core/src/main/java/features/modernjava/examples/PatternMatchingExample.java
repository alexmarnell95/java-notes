package features.modernjava.examples;

/**
 * Pattern matching: instanceof with a binding variable, and type patterns in switch (with guards).
 */
public final class PatternMatchingExample {

    static String describe(Object o) {
        return switch (o) {
            case null -> "null";
            case Integer i when i < 0 -> "negative int " + i;
            case Integer i -> "int " + i;
            case String s -> "string \"" + s + "\"";
            default -> "other: " + o.getClass().getSimpleName();
        };
    }

    public static void main(String[] args) {
        Object value = "text";
        if (value instanceof String s && !s.isEmpty()) { // s is already a String
            System.out.println("instanceof: " + s.toUpperCase());
        }
        System.out.println(describe(-5) + " | " + describe(5) + " | " + describe("hi") + " | "
                + describe(2.0) + " | " + describe(null));
    }
}
