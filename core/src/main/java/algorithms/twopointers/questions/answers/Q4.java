package algorithms.twopointers.questions.answers;

import java.util.Arrays;

/**
 * Q4: Remove duplicates in place: slow and fast pointers.
 *
 * FAST pointer: reads every element. SLOW pointer: where the next KEPT element is written. In a sorted
 * array, duplicates are next to each other, so keep a value only when it differs from the last one kept.
 * O(n) time, O(1) space.
 *
 * Move zeros: the same pattern. Write every non-zero value at `slow`, then fill the rest with zeros.
 * The non-zero values keep their order.
 *
 * Remember:
 * - Slow/fast (read/write) pointers = filtering an array in place, without a second array.
 * - This is what ArrayList.removeIf does internally (it doesn't call remove(i) in a loop, which would be O(n^2)).
 */
public final class Q4 {

    static int removeDuplicates(int[] sorted) {
        if (sorted.length == 0) {
            return 0;
        }
        int slow = 1;                                  // sorted[0] is always kept
        for (int fast = 1; fast < sorted.length; fast++) {
            if (sorted[fast] != sorted[slow - 1]) {
                sorted[slow++] = sorted[fast];
            }
        }
        return slow;
    }

    static void moveZerosToEnd(int[] a) {
        int slow = 0;
        for (int fast = 0; fast < a.length; fast++) {
            if (a[fast] != 0) {
                a[slow++] = a[fast];
            }
        }
        while (slow < a.length) {
            a[slow++] = 0;
        }
    }

    public static void main(String[] args) {
        int[] a = {1, 1, 2, 3, 3, 3, 4};
        int length = removeDuplicates(a);
        System.out.println(length + " " + Arrays.toString(Arrays.copyOf(a, length)));  // 4 [1, 2, 3, 4]

        int[] z = {0, 1, 0, 3, 12};
        moveZerosToEnd(z);
        System.out.println(Arrays.toString(z));                                        // [1, 3, 12, 0, 0]
    }
}
