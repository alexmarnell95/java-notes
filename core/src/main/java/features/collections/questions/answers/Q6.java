package features.collections.questions.answers;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;

/**
 * Q6: Removing while iterating.
 *
 * A for-each loop uses an Iterator behind the scenes. Calling list.remove() changes the list without the
 * iterator knowing, so on its next step the iterator detects the change and throws
 * ConcurrentModificationException. This is called "fail-fast" behaviour.
 *
 * Remember:
 * - Don't add to or remove from a collection while for-each-ing over it.
 * - Fix 1: use the Iterator explicitly and call iterator.remove().
 * - Fix 2 (simplest): list.removeIf(n -> n % 2 == 0).
 * - Despite the name, ConcurrentModificationException usually has nothing to do with threads.
 */
public final class Q6 {

    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6));
        try {
            for (Integer n : numbers) {
                if (n % 2 == 0) {
                    numbers.remove(n);
                }
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("for-each + remove: ConcurrentModificationException");
        }

        List<Integer> viaIterator = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6));
        Iterator<Integer> it = viaIterator.iterator();
        while (it.hasNext()) {
            if (it.next() % 2 == 0) {
                it.remove(); // safe: the iterator does the removing, so it stays in step
            }
        }
        System.out.println("iterator.remove(): " + viaIterator);

        List<Integer> viaRemoveIf = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6));
        viaRemoveIf.removeIf(n -> n % 2 == 0);
        System.out.println("removeIf:          " + viaRemoveIf);
    }
}
