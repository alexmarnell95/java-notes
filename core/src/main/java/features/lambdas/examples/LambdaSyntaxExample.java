package features.lambdas.examples;

import java.util.Comparator;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Lambda syntax: (parameters) -> expression   or   (parameters) -> { statements; return x; }
 *
 * - Brackets around the parameters: optional only for exactly ONE parameter with no type.
 * - Braces: optional if the body is a single expression. Its value is then returned, with no `return`.
 * - With braces, you need `return` (if there's a result) and semicolons.
 * - Parameter types are optional: give all of them or none.
 */
public final class LambdaSyntaxExample {

    public static void main(String[] args) {
        Runnable run = () -> System.out.println("no parameters");
        Function<Integer, Integer> square = x -> x * x;                      // one parameter, no brackets
        BiFunction<Integer, Integer, Integer> add = (a, b) -> a + b;         // two parameters
        Comparator<String> byLength = (String a, String b) -> a.length() - b.length(); // explicit types
        Supplier<String> block = () -> {                                     // block body
            String s = "built";
            return s + " in a block";
        };

        run.run();
        System.out.println(square.apply(5) + " " + add.apply(2, 3) + " " + byLength.compare("aa", "b")); // 25 5 1
        System.out.println(block.get());                                     // built in a block
    }
}
