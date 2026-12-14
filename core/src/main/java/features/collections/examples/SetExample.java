package features.collections.examples;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.TreeSet;

/**
 * Set: no duplicates. HashSet (fast, no order), LinkedHashSet (insertion order), TreeSet (sorted).
 */
public final class SetExample {

    public static void main(String[] args) {
        Set<String> set = new HashSet<>();
        System.out.println(set.add("x"));    // true: added
        System.out.println(set.add("x"));    // false: already there
        System.out.println(set.contains("x"));

        Set<Integer> a = new TreeSet<>(Set.of(1, 2, 3, 4));
        Set<Integer> b = Set.of(3, 4, 5);

        Set<Integer> union = new TreeSet<>(a);
        union.addAll(b);                     // [1, 2, 3, 4, 5]
        Set<Integer> intersection = new TreeSet<>(a);
        intersection.retainAll(b);           // [3, 4]
        Set<Integer> difference = new TreeSet<>(a);
        difference.removeAll(b);             // [1, 2]
        System.out.println(union + " " + intersection + " " + difference);

        Set<String> insertionOrder = new LinkedHashSet<>();
        insertionOrder.add("z");
        insertionOrder.add("a");
        System.out.println(insertionOrder);  // [z, a]
    }
}
