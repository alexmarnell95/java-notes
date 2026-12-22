package algorithms.twopointers.examples;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Slow and fast pointers in the same direction. `fast` reads every element; `slow` marks where the next one to KEEP
 * goes. slow never overtakes fast, so nothing is overwritten before it's been read. In place: O(n) time, O(1) space.
 *
 * Merging uses the same idea on two inputs: one pointer in each, always taking the smaller. (It's the second half of
 * merge sort.)
 */
public final class SlowFastExample {

    /** Keeps the positive values, in order. Returns how many: anything after that is left over. */
    static int keepPositive(int[] a) {
        int slow = 0;
        for (int fast = 0; fast < a.length; fast++) {
            if (a[fast] > 0) {
                a[slow++] = a[fast];
            }
        }
        return slow;
    }

    /** In a sorted array equal values are together, so compare with the last one KEPT. Allows two of each. */
    static int atMostTwoOfEach(int[] sorted) {
        int slow = 0;
        for (int value : sorted) {
            if (slow < 2 || sorted[slow - 2] != value) {
                sorted[slow++] = value;
            }
        }
        return slow;
    }

    static List<String> merge(List<String> a, List<String> b) {
        List<String> merged = new ArrayList<>(a.size() + b.size());
        int i = 0;
        int j = 0;
        while (i < a.size() && j < b.size()) {
            merged.add(a.get(i).compareTo(b.get(j)) <= 0 ? a.get(i++) : b.get(j++));
        }
        merged.addAll(a.subList(i, a.size()));       // one of these is empty: the other holds what's left
        merged.addAll(b.subList(j, b.size()));
        return merged;
    }

    public static void main(String[] args) {
        int[] mixed = {3, -1, 0, 7, -5, 2};
        int kept = keepPositive(mixed);
        Arrays.fill(mixed, kept, mixed.length, 0);   // overwrite the leftovers, from `kept` to the end
        System.out.println(kept + " " + Arrays.toString(mixed)); // 3 [3, 7, 2, 0, 0, 0]

        int[] sorted = {1, 1, 1, 2, 3, 3, 3, 3};
        int length = atMostTwoOfEach(sorted);
        System.out.println(Arrays.toString(Arrays.copyOf(sorted, length))); // [1, 1, 2, 3, 3]

        System.out.println(merge(List.of("ant", "cow"), List.of("bee", "dog", "eel"))); // [ant, bee, cow, dog, eel]
        System.out.println(merge(List.of(), List.of("bee")));                // [bee]
    }
}
