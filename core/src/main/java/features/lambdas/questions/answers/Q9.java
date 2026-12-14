package features.lambdas.questions.answers;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;

/**
 * Q9: Functions that return functions.
 *
 * multiplier(3) returns a NEW function that "remembers" factor = 3 (it captured it). That's called a
 * closure. memoize wraps any function with a cache, without changing the function itself.
 *
 * Remember:
 * - Functions are values: you can pass them in, return them, and store them in fields and maps.
 * - A captured variable lives as long as the lambda that captured it.
 * - computeIfAbsent(key, f) only calls f when the key is missing. That makes it a ready-made memoizer.
 *   (This simple version isn't thread-safe, and the function mustn't call back into the same memoized
 *   function. Recursive memoization needs a different approach: see dynamicprogramming.)
 */
public final class Q9 {

    static IntUnaryOperator multiplier(int factor) {
        return x -> x * factor;
    }

    static <T, R> Function<T, R> memoize(Function<T, R> function) {
        Map<T, R> cache = new HashMap<>();
        return input -> cache.computeIfAbsent(input, function);
    }

    public static void main(String[] args) {
        IntUnaryOperator triple = multiplier(3);
        IntUnaryOperator tenTimes = multiplier(10);
        System.out.println(triple.applyAsInt(5) + " " + tenTimes.applyAsInt(5)); // 15 50

        Function<Integer, Integer> slowSquare = n -> {
            System.out.println("  computing " + n + "^2");
            return n * n;
        };
        Function<Integer, Integer> fastSquare = memoize(slowSquare);
        System.out.println(fastSquare.apply(4));  // computes
        System.out.println(fastSquare.apply(4));  // cached: no "computing" line
        System.out.println(fastSquare.apply(5));  // computes
    }
}
