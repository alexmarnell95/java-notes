package features.generics.examples;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A generic method: declare <T> before the return type. The compiler infers T from the arguments (and from
 * the variable the result is assigned to), so you rarely write it.
 */
public final class GenericMethodExample {

    static <T> List<T> repeat(T item, int times) {
        List<T> result = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            result.add(item);
        }
        return result;
    }

    static <T> void reverse(T[] array) {                // T[] needs an object array: Integer[], not int[]
        for (int i = 0, j = array.length - 1; i < j; i++, j--) {
            T saved = array[i];                         // the usual three-step swap
            array[i] = array[j];
            array[j] = saved;
        }
    }

    static <K, V> Map<V, K> invert(Map<K, V> map) {     // two type parameters
        Map<V, K> result = new HashMap<>();
        map.forEach((key, value) -> result.put(value, key));
        return result;
    }

    public static void main(String[] args) {
        List<String> words = repeat("hi", 3);           // T = String
        List<Integer> zeros = repeat(0, 2);             // T = Integer
        System.out.println(words + " " + zeros);        // [hi, hi, hi] [0, 0]

        Integer[] numbers = {1, 2, 3};
        reverse(numbers);
        System.out.println(Arrays.toString(numbers));   // [3, 2, 1]

        System.out.println(invert(Map.of("one", 1)));   // {1=one}
        System.out.println(List.<Long>of().size());     // 0: saying T explicitly, when there's nothing to infer it from
    }
}
