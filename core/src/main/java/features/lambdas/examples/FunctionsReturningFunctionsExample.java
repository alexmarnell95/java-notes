package features.lambdas.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * A method can build and return a function. The returned lambda remembers ("closes over") the parameters it
 * was created with. This is how you make configurable or wrapped behaviour.
 */
public final class FunctionsReturningFunctionsExample {

    static Predicate<String> longerThan(int length) {
        return s -> s.length() > length;                // remembers `length` after the method has returned
    }

    /** Wraps any supplier so it runs once: later calls reuse the first result. */
    static <T> Supplier<T> once(Supplier<T> original) {
        List<T> saved = new ArrayList<>();              // the lambda captures this list, and can add to it
        return () -> {
            if (saved.isEmpty()) {
                saved.add(original.get());
            }
            return saved.get(0);
        };
    }

    /** Wraps any function so it counts how often each input is used. */
    static <T, R> Function<T, R> counting(Function<T, R> original, Map<T, Integer> counts) {
        return input -> {
            counts.merge(input, 1, Integer::sum);
            return original.apply(input);               // then behaves just like the original
        };
    }

    public static void main(String[] args) {
        Predicate<String> longWord = longerThan(5);
        System.out.println(longWord.test("banana") + " " + longerThan(10).test("banana")); // true false

        Supplier<String> config = once(() -> {
            System.out.println("loading...");           // printed once only
            return "settings";
        });
        System.out.println(config.get());               // settings
        System.out.println(config.get());               // settings

        Map<String, Integer> counts = new TreeMap<>();
        Function<String, Integer> length = counting(String::length, counts);
        length.apply("a");
        length.apply("bb");
        length.apply("a");
        System.out.println(counts);                     // {a=2, bb=1}
    }
}
