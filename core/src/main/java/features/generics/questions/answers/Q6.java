package features.generics.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q6: ? super wildcards and PECS.
 *
 * `List<? super Integer>` means "a list of Integer or some SUPERTYPE of Integer" (Integer, Number or
 * Object). Any of those can safely hold an Integer, so you can ADD Integers. When you read from it, you
 * only know you'll get an Object.
 *
 * PECS: "Producer Extends, Consumer Super".
 * - If a parameter PRODUCES values your method reads, use ? extends T.
 * - If a parameter CONSUMES values your method writes into it, use ? super T.
 * - If it does both, use plain T.
 * In copy(), source produces (extends) and destination consumes (super).
 *
 * Remember:
 * - PECS: read from extends, write to super.
 * - This is exactly how Collections.copy is declared:
 *   <T> void copy(List<? super T> dest, List<? extends T> src).
 * - Wildcards belong in method PARAMETERS. Don't use them in return types: that forces callers to
 *   deal with them.
 */
public final class Q6 {

    static void addNumbers(List<? super Integer> list) {
        list.add(1);
        list.add(2);
        list.add(3);
        Object first = list.get(0); // reading only gives Object
        System.out.println("  first element as Object: " + first);
    }

    static <T> void copy(List<? super T> destination, List<? extends T> source) {
        for (T item : source) {
            destination.add(item);
        }
    }

    public static void main(String[] args) {
        List<Integer> ints = new ArrayList<>();
        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>();
        addNumbers(ints);
        addNumbers(numbers);
        addNumbers(objects);
        System.out.println(ints + " " + numbers + " " + objects);

        List<Number> destination = new ArrayList<>(List.of(0.5));
        copy(destination, List.of(10, 20));      // T = Integer: Integers go into a List<Number>
        System.out.println(destination);          // [0.5, 10, 20]
    }
}
