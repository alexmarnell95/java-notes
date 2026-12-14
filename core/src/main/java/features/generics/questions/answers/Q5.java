package features.generics.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q5: ? extends wildcards.
 *
 * Generics are INVARIANT: List<Integer> is NOT a subtype of List<Number>, even though Integer is a
 * Number. If it were, you could pass a List<Integer> as a List<Number> and add a Double to it, which
 * would corrupt the list. `? extends Number` says "a list of SOME subtype of Number", so you can read
 * Numbers out safely.
 *
 * You can't add to it, because the compiler doesn't know WHICH subtype the list holds. It could be a
 * List<Double>, so adding an Integer can't be allowed. (Only null can be added.)
 *
 * Remember:
 * - List<? extends T>: you can READ elements as T. You can't add. It's a PRODUCER of T.
 * - Arrays are covariant (Integer[] IS-A Number[]), which is why storing the wrong type in one throws
 *   ArrayStoreException at runtime. Generics catch this at compile time instead.
 */
public final class Q5 {

    static double sum(List<? extends Number> numbers) {
        double total = 0;
        for (Number n : numbers) {     // reading as Number is safe
            total += n.doubleValue();
        }
        // numbers.add(1);             <- compile error: it might be a List<Double>
        return total;
    }

    static double sumInvariant(List<Number> numbers) {
        double total = 0;
        for (Number n : numbers) {
            total += n.doubleValue();
        }
        return total;
    }

    public static void main(String[] args) {
        List<Integer> ints = List.of(1, 2, 3);
        List<Double> doubles = List.of(1.5, 2.5);
        System.out.println(sum(ints));    // 6.0
        System.out.println(sum(doubles)); // 4.0

        // sumInvariant(ints);            <- compile error: List<Integer> is not a List<Number>
        List<Number> mixed = new ArrayList<>(List.of(1, 2.5));
        System.out.println(sumInvariant(mixed)); // fine: it really is a List<Number>
    }
}
