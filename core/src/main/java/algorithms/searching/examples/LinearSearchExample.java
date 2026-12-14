package algorithms.searching.examples;

/**
 * Linear search: check every element. O(n), but works on unsorted data.
 */
public final class LinearSearchExample {

    static <T> int indexOf(T[] items, T target) {
        for (int i = 0; i < items.length; i++) {
            if (items[i].equals(target)) {
                return i;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        String[] names = {"Bob", "Alice", "Carol"};
        System.out.println(indexOf(names, "Alice"));   // 1
        System.out.println(indexOf(names, "Dave"));    // -1
    }
}
