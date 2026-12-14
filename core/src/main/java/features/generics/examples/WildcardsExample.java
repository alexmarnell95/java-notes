package features.generics.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * Wildcards and PECS ("Producer Extends, Consumer Super"):
 *   List<? extends T>  : you can read Ts out of it (it produces)
 *   List<? super T>    : you can put Ts into it (it consumes)
 *   List<?>            : any list, read as Object
 */
public final class WildcardsExample {

    static double total(List<? extends Number> numbers) {     // producer: extends
        double sum = 0;
        for (Number n : numbers) {
            sum += n.doubleValue();
        }
        return sum;
    }

    static void fillWithOnes(List<? super Integer> target, int count) { // consumer: super
        for (int i = 0; i < count; i++) {
            target.add(1);
        }
    }

    static int size(List<?> anything) {                       // unbounded: element type doesn't matter
        return anything.size();
    }

    public static void main(String[] args) {
        System.out.println(total(List.of(1, 2, 3)));          // List<Integer> accepted
        System.out.println(total(List.of(1.5, 2.5)));         // List<Double> accepted

        List<Number> numbers = new ArrayList<>();
        fillWithOnes(numbers, 3);                             // List<Number> accepts Integers
        System.out.println(numbers + ", size " + size(numbers));
    }
}
