package features.collections.examples;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;

/**
 * Removing elements while looping. Changing a collection inside a for-each loop throws
 * ConcurrentModificationException: the loop's hidden Iterator notices the collection changed behind its back.
 *
 * Fixes: removeIf (shortest), or an explicit Iterator and it.remove().
 *
 * The check isn't guaranteed: removing the second-to-last element of an ArrayList happens to end the loop
 * quietly instead, and skips the last element. So never rely on the exception.
 */
public final class RemoveWhileIteratingExample {

    static List<String> freshList() {
        return new ArrayList<>(List.of("fig", "banana", "kiwi", "cherry", "plum"));
    }

    public static void main(String[] args) {
        List<String> broken = freshList();
        try {
            for (String fruit : broken) {
                if (fruit.length() > 4) {
                    broken.remove(fruit);                // changes the list the loop is reading
                }
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("caught " + e);           // caught java.util.ConcurrentModificationException
        }

        List<String> withIterator = freshList();
        Iterator<String> it = withIterator.iterator();
        while (it.hasNext()) {
            if (it.next().length() > 4) {
                it.remove();                             // removes the element next() just returned
            }
        }
        System.out.println(withIterator);                // [fig, kiwi, plum]

        List<String> withRemoveIf = freshList();
        withRemoveIf.removeIf(fruit -> fruit.length() > 4);
        System.out.println(withRemoveIf);                // [fig, kiwi, plum]
    }
}
