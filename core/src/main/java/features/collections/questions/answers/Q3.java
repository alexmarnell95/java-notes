package features.collections.questions.answers;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeSet;

/**
 * Q3: The three Sets.
 *
 *   HashSet        no guaranteed order               add/contains O(1)
 *   LinkedHashSet  insertion order                   O(1), slightly more memory
 *   TreeSet        sorted (natural or Comparator)    O(log n)
 *
 * Remember:
 * - HashSet's order can look sorted for small inputs, and it can change between Java versions. Never
 *   rely on it.
 * - HashSet/LinkedHashSet use equals/hashCode. TreeSet uses compareTo/Comparator (see equalshashcode Q8).
 * - TreeSet also offers sorted-set operations: first(), last(), ceiling(x), floor(x), headSet(x), tailSet(x).
 */
public final class Q3 {

    public static void main(String[] args) {
        List<String> input = List.of("banana", "apple", "cherry", "apple");
        Collection<String> hash = new HashSet<>(input);
        Collection<String> linked = new LinkedHashSet<>(input);
        TreeSet<String> tree = new TreeSet<>(input);

        System.out.println("HashSet:       " + hash);    // some order
        System.out.println("LinkedHashSet: " + linked);  // [banana, apple, cherry]
        System.out.println("TreeSet:       " + tree);    // [apple, banana, cherry]
        System.out.println("first after 'b': " + tree.ceiling("b")); // banana
    }
}
