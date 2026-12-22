package features.modernjava.examples;

import java.util.List;

/**
 * Pattern matching: instanceof with a binding variable, and type patterns in switch (with guards).
 * It replaces the old "check the type, then cast to it".
 *
 * In a switch, order matters: the first match wins, so put guarded (when) cases before the plain one.
 */
public final class PatternMatchingExample {

    static String oldStyle(Object o) {
        if (o instanceof List) {
            List<?> list = (List<?>) o;                  // says the type three times
            return "list of " + list.size();
        }
        return "?";
    }

    static String newStyle(Object o) {
        if (o instanceof List<?> list && !list.isEmpty()) { // `list` can be used straight away, after &&
            return "list of " + list.size();
        }
        return "?";
    }

    static String describe(Object o) {
        return switch (o) {
            case null -> "null";                         // without this case, null throws NullPointerException
            case Integer i when i < 0 -> "negative int " + i;
            case Integer i -> "int " + i;
            case String s -> "string \"" + s + "\"";
            default -> "other: " + o.getClass().getSimpleName();
        };
    }

    public static void main(String[] args) {
        System.out.println(oldStyle(List.of(1, 2)) + ", " + newStyle(List.of(1, 2)) + ", " + newStyle(List.of())); // list of 2, list of 2, ?
        System.out.println(describe(-5) + " | " + describe(5) + " | " + describe("hi")); // negative int -5 | int 5 | string "hi"
        System.out.println(describe(2.0) + " | " + describe(null));  // other: Double | null
    }
}
