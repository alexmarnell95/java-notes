package algorithms.searching.examples;

/**
 * Linear search: check every element in turn.
 * Best O(1): it's first. Worst and average O(n).
 * The right choice when the data is unsorted, small, or searched only once (sorting first costs O(n log n)).
 */
public final class LinearSearchExample {

    static <T> int indexOf(T[] items, T target) {
        for (int i = 0; i < items.length; i++) {
            if (items[i].equals(target)) {
                return i;                              // the first match
            }
        }
        return -1;                                     // only after checking them all
    }

    public static void main(String[] args) {
        String[] names = {"Bob", "Alice", "Carol", "Alice"};
        System.out.println(indexOf(names, "Alice"));   // 1
        System.out.println(indexOf(names, "Dave"));    // -1
    }
}
