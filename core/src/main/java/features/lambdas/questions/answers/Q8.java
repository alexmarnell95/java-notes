package features.lambdas.questions.answers;

import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import java.util.function.ToIntFunction;

/**
 * Q8: Primitive and two-argument interfaces.
 *
 * The Int, Long and Double versions exist to avoid BOXING. A Function<Integer, Integer> wraps every int
 * in an Integer object, which costs an allocation and an extra pointer to follow. IntUnaryOperator works
 * on plain ints. This matters in hot loops and in streams (IntStream).
 *
 * Remember:
 * - Naming pattern:
 *     IntXxx        takes an int          (IntPredicate, IntConsumer, IntFunction<R>)
 *     ToIntXxx      returns an int        (ToIntFunction<T>, ToIntBiFunction<T, U>)
 *     XxxOperator   input and output types are the SAME (UnaryOperator<T>, BinaryOperator<T>, IntBinaryOperator)
 *     BiXxx         takes TWO arguments   (BiFunction, BiConsumer, BiPredicate)
 * - There's no TriFunction. For three or more arguments, write your own functional interface.
 */
public final class Q8 {

    public static void main(String[] args) {
        IntPredicate isPositive = n -> n > 0;
        IntUnaryOperator square = n -> n * n;
        ToIntFunction<String> length = String::length;

        BiFunction<String, Integer, String> repeat = String::repeat;
        BinaryOperator<Integer> max = Math::max;

        System.out.println(isPositive.test(-3));      // false
        System.out.println(square.applyAsInt(7));     // 49 (note: applyAsInt, not apply)
        System.out.println(length.applyAsInt("four")); // 4
        System.out.println(repeat.apply("ab", 3));     // ababab
        System.out.println(max.apply(4, 9));           // 9
    }
}
