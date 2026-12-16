package features.keywords.examples;

/**
 * Keywords you'll meet less often:
 *
 * - assert condition : message;   checks something that should ALWAYS be true. Asserts are OFF by
 *   default and only run with java -ea (enable assertions), so never use them for validating input or
 *   anything with side effects: use if + throw for that. Good for internal sanity checks in tests.
 * - strictfp: made floating-point maths identical on every platform. Since Java 17 ALL floating-point
 *   maths is strict, so the keyword does nothing (javac -Xlint warns if you use it).
 * - goto and const: reserved, but do nothing. You can't use them as names.
 * - _ (underscore): since Java 9 it's a keyword; since Java 22 it means "unnamed" (modernjava Q9).
 * - CONTEXTUAL keywords: var, record, yield, sealed, non-sealed, permits, when, module... are only
 *   special in certain places. Elsewhere they're ordinary names, so old code that used them as variable
 *   names still compiles. (var is technically a "reserved type name": you can't name a class var.)
 * - instanceof, enum, interface, package, import, new, return, break, continue, switch, case: everyday
 *   keywords covered by the other topics.
 */
public final class LesserKnownKeywordsExample {

    static int average(int[] values) {
        assert values.length > 0 : "values must not be empty";   // only checked with -ea
        int sum = 0;
        for (int value : values) {
            sum += value;
        }
        return values.length == 0 ? 0 : sum / values.length;
    }

    public static void main(String[] args) {
        boolean assertsOn = false;
        assert assertsOn = true;                                  // a common trick: only runs with -ea
        System.out.println("assertions enabled: " + assertsOn);
        System.out.println("average of nothing: " + average(new int[0]) + " (no error without -ea)");

        String record = "contextual keywords";                    // record, var, permits as names: fine
        int permits = 2;
        var var = record + " can still be names (" + permits + " shown)";
        System.out.println(var);
        // assertions enabled: false
        // average of nothing: 0 (no error without -ea)
        // contextual keywords can still be names (2 shown)
        //
        // with java -ea: AssertionError: values must not be empty
    }
}
