package features.lambdas.questions.answers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Q1: From anonymous class to lambda.
 *
 * A lambda is a short way to write an implementation of an interface that has exactly ONE abstract
 * method (a "functional interface"). It's an anonymous function: (parameters) -> body. The compiler works
 * out which interface and method it implements from where it's used.
 *
 * Remember:
 * - A lambda can be used anywhere a FUNCTIONAL INTERFACE is expected: Comparator, Runnable, Callable, and
 *   everything in java.util.function.
 * - Parameter types are inferred from the interface. Here (a, b) are Strings because it's a Comparator<String>.
 * - Unlike an anonymous class, `this` inside a lambda means the ENCLOSING object, not the lambda.
 */
public final class Q1 {

    public static void main(String[] args) {
        List<String> names = new ArrayList<>(List.of("Christopher", "Al", "Bob"));

        names.sort(new Comparator<String>() {          // anonymous class: 6 lines
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        });
        System.out.println(names);

        names.sort((a, b) -> Integer.compare(b.length(), a.length())); // lambda: 1 line (reversed this time)
        System.out.println(names);
    }
}
