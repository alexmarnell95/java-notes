package features.lambdas.questions.answers;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Q4: Lambda syntax.
 *
 * Remember:
 * - Brackets around parameters are optional ONLY for exactly one parameter with no type: x -> ...
 *   No parameters needs () and two or more need (a, b).
 * - Braces and `return` are optional when the body is a single EXPRESSION. Its value is returned
 *   automatically. With braces you need statements, and an explicit return if there's a result.
 * - Parameter types are usually inferred. You can write them, or use var, but it's all or none:
 *   (String a, b) won't compile.
 */
public final class Q4 {

    public static void main(String[] args) {
        Runnable noParams = () -> System.out.println("no parameters");
        Function<String, String> oneParam = s -> s + "!";
        BiFunction<Integer, Integer, Integer> twoParams = (a, b) -> a + b;
        BiFunction<String, Integer, String> explicitTypes = (String s, Integer n) -> s.repeat(n);
        Supplier<String> blockBody = () -> {
            String greeting = "hello";
            return greeting.toUpperCase();   // block body: return is required
        };

        noParams.run();
        System.out.println(oneParam.apply("hi"));
        System.out.println(twoParams.apply(2, 3));
        System.out.println(explicitTypes.apply("ab", 3));
        System.out.println(blockBody.get());
    }
}
