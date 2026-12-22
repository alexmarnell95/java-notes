package features.collections.examples;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * List: ordered, indexed, allows duplicates.
 *
 *   Operation          ArrayList                           LinkedList
 *   get(i)             O(1): straight to the array slot    O(n): walks node by node
 *   add(e) at the end  O(1) amortised: sometimes grows     O(1)
 *   add(0, e)          O(n): shifts everything right       O(1): links a new first node
 *   remove in middle   O(n): shifts                        O(n): has to walk there first
 *
 * Use ArrayList by default. Its elements sit together in one array, which uses less memory and is fast for
 * the CPU to read. LinkedList has a node object per element, and rarely wins. If you add and remove at the
 * ends, use ArrayDeque.
 */
public final class ListExample {

    public static void main(String[] args) {
        basics();
        System.out.println("adding 100,000 at the front:");
        System.out.println("  ArrayList  " + timeAddFirst(new ArrayList<>()) + " ms");  // slower: O(n) each time
        System.out.println("  LinkedList " + timeAddFirst(new LinkedList<>()) + " ms"); // faster: O(1) each time
    }

    static void basics() {
        List<String> list = new ArrayList<>();
        list.add("a");                       // append
        list.add("c");
        list.add(1, "b");                    // insert at index
        list.set(0, "A");                    // replace
        System.out.println(list);            // [A, b, c]
        System.out.println(list.get(1));     // b
        System.out.println(list.indexOf("c") + " " + list.contains("z")); // 2 false
        list.remove("b");                    // by value (list.remove(0) would remove by index)
        list.sort(null);                     // natural order (or pass a Comparator)
        for (String s : list) {
            System.out.print(s + " ");
        }
        System.out.println();
    }

    /** How to time something: read System.nanoTime() before and after, then convert to milliseconds. */
    static long timeAddFirst(List<Integer> list) {
        long start = System.nanoTime();
        for (int i = 0; i < 100_000; i++) {
            list.add(0, i);
        }
        return (System.nanoTime() - start) / 1_000_000;
    }
}
