package features.lambdas.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The four kinds of method reference.
 */
public final class MethodReferenceExample {

    public static void main(String[] args) {
        Function<String, Integer> staticRef = Integer::parseInt;               // ClassName::staticMethod
        String greeting = "hello";
        Supplier<Integer> boundRef = greeting::length;                         // object::instanceMethod
        BiFunction<String, String, Boolean> unboundRef = String::startsWith;   // ClassName::instanceMethod
        Supplier<List<String>> constructorRef = ArrayList::new;                // ClassName::new

        System.out.println(staticRef.apply("12") + 1);              // 13
        System.out.println(boundRef.get());                         // 5
        System.out.println(unboundRef.apply("lambda", "lam"));      // true: "lambda".startsWith("lam")
        System.out.println(constructorRef.get().isEmpty());         // true
    }
}
