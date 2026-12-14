package features.lambdas.examples;

import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * The main interfaces in java.util.function, and the method you call on each.
 */
public final class BuiltInFunctionalInterfacesExample {

    public static void main(String[] args) {
        Supplier<String> supplier = () -> "supplied";              // () -> T        get()
        Consumer<String> consumer = s -> System.out.println(s);    // T -> void      accept(t)
        Function<String, Integer> function = String::length;       // T -> R         apply(t)
        Predicate<String> predicate = String::isEmpty;             // T -> boolean   test(t)
        UnaryOperator<String> unary = String::toUpperCase;         // T -> T         apply(t)
        BiFunction<Integer, Integer, Integer> bi = Math::max;      // (T, U) -> R    apply(t, u)

        consumer.accept(supplier.get());
        System.out.println(function.apply("hello") + " " + predicate.test("") + " "
                + unary.apply("up") + " " + bi.apply(3, 8));
    }
}
