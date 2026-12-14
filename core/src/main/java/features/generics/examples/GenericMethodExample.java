package features.generics.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * A generic method: declare <T> before the return type. T is inferred from the arguments.
 */
public final class GenericMethodExample {

    static <T> List<T> repeat(T item, int times) {
        List<T> result = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            result.add(item);
        }
        return result;
    }

    public static void main(String[] args) {
        List<String> words = repeat("hi", 3);           // T = String
        List<Integer> zeros = repeat(0, 2);             // T = Integer
        System.out.println(words + " " + zeros);
    }
}
