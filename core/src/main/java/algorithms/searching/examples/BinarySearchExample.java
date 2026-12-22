package algorithms.searching.examples;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Binary search: halve the sorted range each step. O(log n). Plus the JDK's versions.
 *
 * - The input MUST be sorted. On unsorted data it gives wrong answers, not an error.
 * - (low + high) / 2 overflows for huge arrays, and gives a negative index. low + (high - low) / 2 can't.
 * - Each step halves the range: 1,000 elements take at most 10 steps, and 1,000,000,000 at most 30.
 */
public final class BinarySearchExample {

    static int binarySearch(int[] sorted, int target) {
        int low = 0;
        int high = sorted.length - 1;
        while (low <= high) {                      // <= : a range of one element still needs checking
            int mid = low + (high - low) / 2;
            if (sorted[mid] == target) {
                return mid;
            } else if (sorted[mid] < target) {
                low = mid + 1;                     // the +1 and -1 matter: without them the loop may never end
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] sorted = {2, 4, 6, 8, 10};
        System.out.println(binarySearch(sorted, 8));                         // 3
        System.out.println(binarySearch(sorted, 5));                         // -1
        System.out.println(Arrays.binarySearch(sorted, 8));                  // 3
        System.out.println(Arrays.binarySearch(sorted, 5));                  // -3 = -(insertion point 2) - 1
        System.out.println(Collections.binarySearch(List.of("a", "c", "e"), "c")); // 1
    }
}
