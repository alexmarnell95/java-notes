package algorithms.searching.questions.answers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Q4: Insertion point, like Arrays.binarySearch.
 *
 * When the loop ends without a match, `low` is exactly where the target WOULD go to keep the array
 * sorted. Returning -(low) - 1 encodes that in a negative number.
 *
 * Why - 1: the insertion point can be 0. -0 == 0 would look like "found at index 0". Subtracting 1
 * makes every "not found" result negative: -1 means "insert at 0", -2 "insert at 1", and so on.
 * Decode it with insertionPoint = -result - 1.
 *
 * Remember:
 * - Arrays.binarySearch and Collections.binarySearch return index >= 0 if found, otherwise
 *   -(insertionPoint) - 1.
 * - With duplicates, they return ANY matching index, not necessarily the first (see Q3).
 * - Inserting into an ArrayList is still O(n), because the elements after it shift. A TreeSet or
 *   TreeMap keeps things sorted with O(log n) inserts.
 */
public final class Q4 {

    static int binarySearch(List<Integer> sorted, int target) {
        int low = 0;
        int high = sorted.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int value = sorted.get(mid);
            if (value == target) {
                return mid;
            } else if (value < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -(low) - 1;
    }

    static void insertSorted(List<Integer> sorted, int value) {
        int result = binarySearch(sorted, value);
        int index = result >= 0 ? result : -result - 1;
        sorted.add(index, value);
    }

    public static void main(String[] args) {
        List<Integer> list = new ArrayList<>(List.of(10, 20, 30));
        System.out.println(binarySearch(list, 20) + " vs JDK " + Arrays.binarySearch(new int[] {10, 20, 30}, 20)); // 1 vs JDK 1
        System.out.println(binarySearch(list, 25) + " vs JDK " + Arrays.binarySearch(new int[] {10, 20, 30}, 25)); // -3 vs JDK -3
        System.out.println(binarySearch(list, 5) + " vs JDK " + Arrays.binarySearch(new int[] {10, 20, 30}, 5));   // -1 vs JDK -1

        for (int v : new int[] {25, 5, 35, 20}) {
            insertSorted(list, v);
        }
        System.out.println(list);    // [5, 10, 20, 20, 25, 30, 35]
    }
}
