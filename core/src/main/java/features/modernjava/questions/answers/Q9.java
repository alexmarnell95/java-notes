package features.modernjava.questions.answers;

import java.util.List;
import java.util.function.BiFunction;

/**
 * Q9: Unnamed variables _.
 *
 * `_` (Java 22+) declares a variable or pattern you deliberately won't use. It's better than a made-up
 * name like `ignored` because:
 * - it tells the reader, and the compiler, that the value is intentionally unused
 * - it can't be used by accident, because there's nothing to refer to
 * - you can have several `_` in the same scope
 *
 * Remember:
 * - Where it works: pattern components (Point(var x, _)), catch parameters, lambda parameters, for-each
 *   and for loop variables, try-with-resources variables, and local variables whose value is unused.
 * - case Point(var x, _) matches any y and doesn't name it.
 */
public final class Q9 {

    static int xOf(Object o) {
        if (o instanceof Q8.Point(var x, _)) {        // don't care about y
            return x;
        }
        return -1;
    }

    static int parseOrZero(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException _) {          // the exception itself isn't needed
            return 0;
        }
    }

    public static void main(String[] args) {
        System.out.println(xOf(new Q8.Point(7, 99)));
        System.out.println(parseOrZero("oops"));

        BiFunction<String, Integer, String> firstOnly = (s, _) -> s; // second parameter ignored
        System.out.println(firstOnly.apply("kept", 123));

        int count = 0;
        for (var _ : List.of("a", "b", "c")) {         // only counting, not using the element
            count++;
        }
        System.out.println(count);
    }
}
