package features.modernjava.questions.answers;

/**
 * Q5: Pattern matching for instanceof.
 *
 * `o instanceof String s` tests the type AND, if it matches, declares s already cast. That removes the
 * repeated type name and the risk of casting to the wrong type.
 *
 * Remember:
 * - The pattern variable is only in scope where the match is DEFINITELY true:
 *   inside the if, after && in the same condition, or after an early-return `if (!(o instanceof X x)) return;`.
 * - `o instanceof String s && s.length() > 3` works, because s is only used once the test has passed.
 *   With || it wouldn't compile, since s might not be assigned.
 * - It's the foundation of the pattern-matching switch (Q7).
 */
public final class Q5 {

    static String describe(Object o) {
        if (o instanceof String s && s.isBlank()) {
            return "a blank String";
        }
        if (o instanceof String s) {
            return "String of length " + s.length();
        }
        if (o instanceof Integer i) {
            return "Integer " + i;
        }
        return "something else";
    }

    public static void main(String[] args) {
        System.out.println(describe("hello"));
        System.out.println(describe("   "));
        System.out.println(describe(42));
        System.out.println(describe(3.14));
    }
}
