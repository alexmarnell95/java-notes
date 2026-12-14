package features.lambdas.examples;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Combining functions: Predicate and/or/negate, Function andThen/compose.
 */
public final class ComposingFunctionsExample {

    public static void main(String[] args) {
        Predicate<String> longWord = s -> s.length() > 5;
        Predicate<String> startsWithA = s -> s.startsWith("a");
        Predicate<String> both = longWord.and(startsWithA);
        Predicate<String> either = longWord.or(startsWithA);
        Predicate<String> notLong = longWord.negate();

        System.out.println(both.test("avocado") + " " + either.test("apple") + " " + notLong.test("fig"));

        Function<Integer, Integer> doubleIt = x -> x * 2;
        Function<Integer, Integer> addTen = x -> x + 10;
        System.out.println(doubleIt.andThen(addTen).apply(5));  // (5*2)+10 = 20
        System.out.println(doubleIt.compose(addTen).apply(5));  // (5+10)*2 = 30
    }
}
