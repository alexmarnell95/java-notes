package features.collections.examples;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Set: no duplicates (decided by equals and hashCode, or by compareTo in a TreeSet).
 *
 *   Type           Iteration order         add/contains/remove
 *   HashSet        no guaranteed order     O(1)
 *   LinkedHashSet  insertion order         O(1), with a little more memory for the links
 *   TreeSet        sorted                  O(log n)
 *
 * Use HashSet by default, LinkedHashSet to keep insertion order, and TreeSet to keep elements sorted.
 */
public final class SetExample {

    public static void main(String[] args) {
        Set<String> set = new HashSet<>();
        System.out.println(set.add("x"));    // true: added
        System.out.println(set.add("x"));    // false: already there
        System.out.println(set.contains("x")); // true

        // The same elements in each type: only the order differs
        List<String> cities = List.of("Rome", "Oslo", "Lima", "Rome", "Cairo");
        System.out.println(new HashSet<>(cities));        // no guaranteed order: don't rely on it
        System.out.println(new LinkedHashSet<>(cities));  // [Rome, Oslo, Lima, Cairo]
        System.out.println(new TreeSet<>(cities));        // [Cairo, Lima, Oslo, Rome]

        // Set maths: copy first, because these methods change the set they're called on
        Set<Integer> a = Set.of(1, 2, 3, 4);
        Set<Integer> b = Set.of(3, 4, 5);
        Set<Integer> union = new TreeSet<>(a);
        union.addAll(b);
        Set<Integer> intersection = new TreeSet<>(a);
        intersection.retainAll(b);
        Set<Integer> difference = new TreeSet<>(a);
        difference.removeAll(b);
        System.out.println(union + " " + intersection + " " + difference); // [1, 2, 3, 4, 5] [3, 4] [1, 2]
    }
}
