package features.generics.questions.answers;

import java.util.Arrays;
import java.util.List;

/**
 * Q3: Generic methods.
 *
 * Java works out T from the arguments you pass. This is called TYPE INFERENCE. firstOrDefault(names, "none")
 * makes T = String, because both arguments are Strings.
 *
 * Remember:
 * - A generic method declares its own type parameters BEFORE the return type: static <T> T first(...)
 * - They're independent of any class type parameters, so a generic method can live in a normal class.
 * - You rarely need to write the type explicitly, but you can: Q3.<String>firstOrDefault(list, "x").
 */
public final class Q3 {

    static <T> T firstOrDefault(List<T> list, T defaultValue) {
        return list.isEmpty() ? defaultValue : list.get(0);
    }

    static <T> void swap(T[] array, int i, int j) {
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }

    static <A, B> Q2.Pair<A, B> pairOf(A a, B b) {
        return new Q2.Pair<>(a, b);
    }

    public static void main(String[] args) {
        List<String> names = List.of("Alice", "Bob");
        String first = firstOrDefault(names, "none");                // T inferred as String
        Integer missing = firstOrDefault(List.<Integer>of(), -1);    // T = Integer
        System.out.println(first + ", " + missing);

        String[] letters = {"a", "b", "c"};
        swap(letters, 0, 2);
        System.out.println(Arrays.toString(letters));                // [c, b, a]

        Q2.Pair<String, Double> pair = pairOf("pi", 3.14);           // A = String, B = Double
        System.out.println(pair);
    }
}
