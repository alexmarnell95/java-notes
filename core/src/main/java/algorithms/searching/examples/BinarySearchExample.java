package algorithms.searching.examples;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Binary search: halve the sorted range each step. O(log n). Plus the JDK's versions.
 */
public final class BinarySearchExample {

    static int binarySearch(int[] sorted, int target) {
        int low = 0;
        int high = sorted.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;      // avoids int overflow
            if (sorted[mid] == target) {
                return mid;
            } else if (sorted[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] sorted = {2, 4, 6, 8, 10};
        System.out.println(binarySearch(sorted, 8));                         // 3
        System.out.println(Arrays.binarySearch(sorted, 8));                  // 3
        System.out.println(Arrays.binarySearch(sorted, 5));                  // -3 = -(insertion point 2) - 1
        System.out.println(Collections.binarySearch(List.of("a", "c", "e"), "c")); // 1
    }
}
