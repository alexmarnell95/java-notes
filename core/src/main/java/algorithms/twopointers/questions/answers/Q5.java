package algorithms.twopointers.questions.answers;

import java.util.Arrays;

/**
 * Q5: Merge two sorted arrays.
 *
 * One pointer into each array. Copy the smaller current element and advance that pointer. When one
 * array runs out, copy the rest of the other. O(n + m).
 * Seen before: this is exactly merge sort's MERGE step (sorting Q4).
 *
 * Remember:
 * - Two sorted inputs -> one pointer each, always take the smaller.
 * - Use <= to take from the first array on ties. That keeps the merge stable.
 * - Merging INTO the first array when it has spare space at the end: fill it from the BACK so nothing
 *   is overwritten before it's read.
 */
public final class Q5 {

    static int[] merge(int[] a, int[] b) {
        int[] result = new int[a.length + b.length];
        int i = 0;
        int j = 0;
        int k = 0;
        while (i < a.length && j < b.length) {
            result[k++] = a[i] <= b[j] ? a[i++] : b[j++];
        }
        while (i < a.length) {
            result[k++] = a[i++];
        }
        while (j < b.length) {
            result[k++] = b[j++];
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(merge(new int[] {1, 4, 7, 10}, new int[] {2, 3, 8}))); // [1, 2, 3, 4, 7, 8, 10]
        System.out.println(Arrays.toString(merge(new int[] {}, new int[] {5})));                  // [5]
    }
}
