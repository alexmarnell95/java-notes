package features.lambdas.examples;

import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.IntBinaryOperator;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;

/**
 * Primitive and two-argument functional interfaces.
 *
 *   IntPredicate            int -> boolean          test
 *   IntUnaryOperator        int -> int              applyAsInt
 *   IntBinaryOperator       (int, int) -> int       applyAsInt
 *   IntFunction<R>          int -> R                apply
 *   ToIntFunction<T>        T -> int                applyAsInt
 *   BiFunction<T, U, R>     (T, U) -> R             apply
 *   BinaryOperator<T>       (T, T) -> T             apply
 *
 * The Int versions (and Long and Double ones) exist to avoid boxing: Function<Integer, Integer> creates
 * Integer objects for its input and its result, which is slow in a tight loop.
 */
public final class PrimitiveFunctionsExample {

    public static void main(String[] args) {
        IntPredicate isTeen = age -> age >= 13 && age <= 19;
        IntUnaryOperator nextLeapYear = year -> year + (4 - year % 4);
        IntBinaryOperator area = (width, height) -> width * height;
        IntFunction<String> stars = n -> "*".repeat(n);
        ToIntFunction<String> vowels = s -> s.replaceAll("[^aeiou]", "").length();
        BiFunction<String, Double, String> priceTag = (name, price) -> name + " £" + price;
        BinaryOperator<String> longer = (a, b) -> a.length() >= b.length() ? a : b;

        System.out.println(isTeen.test(15));                      // true
        System.out.println(nextLeapYear.applyAsInt(2026));        // 2028
        System.out.println(area.applyAsInt(3, 4));                // 12
        System.out.println(stars.apply(3));                       // ***
        System.out.println(vowels.applyAsInt("education"));       // 5
        System.out.println(priceTag.apply("Tea", 2.5));           // Tea £2.5
        System.out.println(longer.apply("cat", "horse"));         // horse
    }
}
