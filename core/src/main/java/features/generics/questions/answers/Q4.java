package features.generics.questions.answers;

import java.util.List;

/**
 * Q4: Bounded type parameters.
 *
 * With a plain <T>, the compiler only knows T is SOME Object, so it won't let you call compareTo on it.
 * The bound <T extends Comparable<T>> promises that every T has compareTo, so the code compiles, and
 * callers can only pass types that really are comparable.
 *
 * Remember:
 * - <T extends X> means "T is X or a subtype of X". `extends` is used for both classes and interfaces here.
 * - Several bounds: <T extends Number & Comparable<T>>. A class, if any, must be listed first.
 * - The fully general form is <T extends Comparable<? super T>>, which also allows types that inherit
 *   compareTo from a parent (see Q9 and Q12). It's what Collections.max uses.
 */
public final class Q4 {

    static <T extends Comparable<T>> T max(List<T> list) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("empty list");
        }
        T best = list.get(0);
        for (T item : list) {
            if (item.compareTo(best) > 0) { // allowed because T extends Comparable<T>
                best = item;
            }
        }
        return best;
    }

    public static void main(String[] args) {
        System.out.println(max(List.of(3, 9, 4)));                 // 9
        System.out.println(max(List.of("pear", "apple", "zebra"))); // zebra
        // max(List.of(new Object()));  <- compile error: Object isn't Comparable
    }
}
