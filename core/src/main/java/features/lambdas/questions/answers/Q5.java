package features.lambdas.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Q5: Method references.
 *
 *   Lambda                                Method reference      Kind
 *   s -> Integer.parseInt(s)              Integer::parseInt     STATIC method
 *   s -> System.out.println(s)            System.out::println   method of a PARTICULAR object (bound)
 *   s -> s.toUpperCase()                  String::toUpperCase   method of the ARGUMENT itself (unbound)
 *   () -> new ArrayList<String>()         ArrayList::new        CONSTRUCTOR
 *
 * Remember:
 * - A method reference is shorthand for a lambda that does nothing but call one existing method.
 * - Type::instanceMethod (unbound) uses the FIRST parameter as the object the method is called on.
 *   That's how String::compareToIgnoreCase can be a Comparator<String>: (a, b) -> a.compareToIgnoreCase(b).
 * - Use them when they read more clearly than the lambda. If you'd need to add arguments or logic,
 *   stick with a lambda.
 */
public final class Q5 {

    public static void main(String[] args) {
        Function<String, Integer> parse = Integer::parseInt;
        Consumer<String> print = System.out::println;
        Function<String, String> upper = String::toUpperCase;
        Supplier<List<String>> newList = ArrayList::new;

        List<String> list = newList.get();
        list.add(upper.apply("hello"));
        list.add(String.valueOf(parse.apply("42") + 1));
        list.forEach(print);                                 // HELLO, 43

        List<String> names = new ArrayList<>(List.of("bob", "Alice", "carol"));
        names.sort(String::compareToIgnoreCase);             // unbound, with two parameters
        System.out.println(names);
    }
}
