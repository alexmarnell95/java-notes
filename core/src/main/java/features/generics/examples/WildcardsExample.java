package features.generics.examples;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

/**
 * Wildcards and PECS ("Producer Extends, Consumer Super"), named from the parameter's point of view:
 *   List<? extends T>  : you read Ts out of it (it produces). You can't add to it.
 *   List<? super T>    : you put Ts into it (it consumes). Reading only gives you Object.
 *   List<T>            : you do both, so it has to be exact.
 *   List<?>            : the element type doesn't matter. Read as Object, and add nothing but null.
 *
 * They're needed because generics are INVARIANT: an Integer is a Number, but a List<Integer> is NOT a
 * List<Number>. If it were, you could add a Double to someone's list of Integers.
 */
public final class WildcardsExample {

    static double largest(Collection<? extends Number> numbers) {  // producer: extends
        double best = Double.NEGATIVE_INFINITY;
        for (Number n : numbers) {
            best = Math.max(best, n.doubleValue());
        }
        // numbers.add(1);      <- compile error: it might really be a List<Double>
        return best;
    }

    static double largestStrict(Collection<Number> numbers) {      // no wildcard: only exactly Number
        return largest(numbers);
    }

    static void addSquares(Collection<? super Integer> target, int count) { // consumer: super
        for (int i = 1; i <= count; i++) {
            target.add(i * i);                                     // an Integer fits in all of them
        }
        // Integer n = target.iterator().next();   <- compile error: all we know is that it's an Object
    }

    /** One of each: reads from source, writes to target. */
    static <T> void moveFirst(List<? extends T> source, List<? super T> target) {
        target.add(source.get(0));
        source.remove(0);                     // removing and clear() are fine: they don't put a T in
    }

    static boolean hasDuplicates(List<?> anything) {               // unbounded: any element type
        return new HashSet<>(anything).size() < anything.size();
    }

    /** Takes elements out AND puts them back, so a wildcard won't do: it needs one named type, T. */
    static <T> void duplicateFirst(List<T> list) {
        list.add(list.get(0));                // with List<?>: "Object cannot be converted to CAP#1"
    }

    public static void main(String[] args) {
        List<Integer> ints = new ArrayList<>(List.of(3, 7));
        System.out.println(largest(ints));                         // 7.0
        System.out.println(largest(List.of(1.5, 2.5)));            // 2.5
        // largestStrict(ints);   <- compile error: List<Integer> cannot be converted to Collection<Number>
        System.out.println(largestStrict(List.of(1, 2.5)));        // 2.5: an inline list is inferred to fit

        List<Number> numbers = new ArrayList<>(List.of(0.5));
        List<Object> objects = new ArrayList<>(List.of("x"));
        addSquares(numbers, 2);
        addSquares(objects, 3);
        System.out.println(numbers + " " + objects);               // [0.5, 1, 4] [x, 1, 4, 9]

        moveFirst(ints, numbers);                                  // List<Integer> into List<Number>
        System.out.println(ints + " " + numbers);                  // [7] [0.5, 1, 4, 3]

        duplicateFirst(ints);
        System.out.println(ints + " " + hasDuplicates(ints));      // [7, 7] true
    }
}
