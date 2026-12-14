package features.lambdas.questions.answers;

import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Q3: Supplier, Consumer, Function, Predicate.
 *
 *   Supplier<T>     () -> T          T get()           produces a value
 *   Consumer<T>     T -> void        void accept(T)    uses a value
 *   Function<T, R>  T -> R           R apply(T)        converts a value
 *   Predicate<T>    T -> boolean     boolean test(T)   checks a value
 *
 * Remember:
 * - These four cover most needs. Learn their method names (get, accept, apply, test), because that's
 *   what you call to run them.
 * - Many JDK APIs take them: Optional.orElseGet(Supplier), Iterable.forEach(Consumer),
 *   Map.computeIfAbsent(key, Function), Collection.removeIf(Predicate), and all of streams.
 */
public final class Q3 {

    public static void main(String[] args) {
        Supplier<String> randomId = () -> UUID.randomUUID().toString().substring(0, 8);
        Consumer<String> printer = message -> System.out.println("> " + message);
        Function<String, Integer> length = s -> s.length();
        Predicate<Integer> isEven = n -> n % 2 == 0;

        printer.accept("id " + randomId.get());
        printer.accept("length of 'lambda' = " + length.apply("lambda"));
        printer.accept("is 4 even? " + isEven.test(4));
    }
}
