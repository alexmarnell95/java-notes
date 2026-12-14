package algorithms.twopointers.questions.answers;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Q3: Pair with a target sum in a sorted array.
 *
 * O(n^2): try every pair.
 * O(n) with two pointers: start at both ends. sum < target -> move LEFT up (to a bigger number).
 * sum > target -> move RIGHT down. Equal -> found.
 *
 * Safe because the array is sorted. If a[left] + a[right] is too small, then a[left] plus ANY element
 * (all of them are <= a[right]) is too small as well. So a[left] can never be part of the answer, and
 * we can drop it. Each step rules out one element for good.
 *
 * Unsorted: either sort first (O(n log n)), or use a HashMap of "value -> index" while scanning once,
 * checking whether target - value has been seen (O(n) time, O(n) space). That's the classic "two sum".
 *
 * Remember:
 * - Sorted data + pairs = think two pointers.
 * - Unsorted + "have I seen the complement?" = think HashSet or HashMap.
 */
public final class Q3 {

    static int[] pairSlow(int[] sorted, int target) {
        for (int i = 0; i < sorted.length; i++) {
            for (int j = i + 1; j < sorted.length; j++) {
                if (sorted[i] + sorted[j] == target) {
                    return new int[] {i, j};
                }
            }
        }
        return new int[0];
    }

    static int[] pairTwoPointers(int[] sorted, int target) {
        int left = 0;
        int right = sorted.length - 1;
        while (left < right) {
            int sum = sorted[left] + sorted[right];
            if (sum == target) {
                return new int[] {left, right};
            } else if (sum < target) {
                left++;
            } else {
                right--;
            }
        }
        return new int[0];
    }

    static int[] pairUnsorted(int[] values, int target) {
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < values.length; i++) {
            Integer j = seen.get(target - values[i]);
            if (j != null) {
                return new int[] {j, i};
            }
            seen.put(values[i], i);
        }
        return new int[0];
    }

    public static void main(String[] args) {
        int[] sorted = {1, 3, 4, 6, 8, 11};
        System.out.println(Arrays.toString(pairSlow(sorted, 10)));          // [2, 3] (4 + 6)
        System.out.println(Arrays.toString(pairTwoPointers(sorted, 10)));   // [2, 3] (4 + 6)
        System.out.println(Arrays.toString(pairTwoPointers(sorted, 100)));  // []
        System.out.println(Arrays.toString(pairUnsorted(new int[] {8, 1, 6, 4}, 10))); // [2, 3] (6 + 4)
    }
}
