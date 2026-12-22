package algorithms.searching.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * Binary search for a BOUNDARY: the first index whose value is >= target. It doesn't stop when it finds the
 * target. It remembers the best answer so far, and keeps looking further left. O(log n), even with duplicates.
 *
 * One method answers several questions:
 *   first occurrence   firstAtLeast(t), if the value there really is t
 *   last occurrence    firstAtLeast(t + 1) - 1. (Or mirror the search: on a match, save it and go right)
 *   insertion point    firstAtLeast(t)
 *
 * Arrays.binarySearch returns -(insertionPoint) - 1 for a missing value. The - 1 is there because an insertion
 * point of 0 would give -0, which is 0, and look like "found at index 0".
 */
public final class BoundarySearchExample {

    static int firstAtLeast(List<Integer> sorted, int target) {
        int low = 0;
        int high = sorted.size() - 1;
        int answer = sorted.size();                    // if nothing is big enough: just past the end
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sorted.get(mid) >= target) {
                answer = mid;                          // good, but there may be an earlier one
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return answer;
    }

    static boolean contains(List<Integer> sorted, int target) {
        int i = firstAtLeast(sorted, target);
        return i < sorted.size() && sorted.get(i) == target;
    }

    /** What the JDK returns: found -> index, missing -> -(insertion point) - 1. */
    static int jdkStyle(List<Integer> sorted, int target) {
        int i = firstAtLeast(sorted, target);
        return contains(sorted, target) ? i : -i - 1;
    }

    public static void main(String[] args) {
        List<Integer> scores = new ArrayList<>(List.of(4, 7, 7, 7, 9));
        int first = firstAtLeast(scores, 7);
        int last = firstAtLeast(scores, 8) - 1;
        System.out.println(first + " to " + last + ", count " + (last - first + 1)); // 1 to 3, count 3
        System.out.println(contains(scores, 5));       // false

        int result = jdkStyle(scores, 5);
        System.out.println(result + " means insert at " + (-result - 1)); // -2 means insert at 1
        scores.add(-result - 1, 5);                    // add(index, value) shifts the rest along
        System.out.println(scores);                    // [4, 5, 7, 7, 7, 9]
    }
}
