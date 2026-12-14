package algorithms.twopointers.questions.answers;

import java.util.Arrays;

/**
 * Q1: Reverse an array in place.
 *
 * One pointer at each end. Swap them, then move both towards the middle until they meet.
 * Time O(n) (n/2 swaps). Extra space O(1).
 *
 * Remember:
 * - TWO POINTERS: two indexes moving through the data (towards each other, or in the same direction)
 *   so that a nested O(n^2) loop becomes a single O(n) pass.
 * - Loop while (left < right). When they meet or cross, every pair has been handled.
 */
public final class Q1 {

    static void reverse(int[] a) {
        int left = 0;
        int right = a.length - 1;
        while (left < right) {
            int tmp = a[left];
            a[left] = a[right];
            a[right] = tmp;
            left++;
            right--;
        }
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 4, 5};
        reverse(a);
        System.out.println(Arrays.toString(a));    // [5, 4, 3, 2, 1]
        int[] even = {1, 2, 3, 4};
        reverse(even);
        System.out.println(Arrays.toString(even)); // [4, 3, 2, 1]
    }
}
