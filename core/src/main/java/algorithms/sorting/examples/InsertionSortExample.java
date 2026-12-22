package algorithms.sorting.examples;

import java.util.Arrays;

/**
 * Insertion sort: shift bigger elements right and drop each value into place, like sorting a hand of cards.
 * O(n^2), but O(n) if nearly sorted: each value then moves only a step or two.
 *
 * Real libraries use it for small arrays (under about 50 elements), and for the small pieces left by quick sort and
 * merge sort: with no recursion or extra memory, it beats the "faster" sorts there.
 */
public final class InsertionSortExample {

    /** Returns the number of shifts, to show how much work was needed. */
    static int insertionSort(int[] a) {
        int shifts = 0;
        for (int i = 1; i < a.length; i++) {      // a[0..i-1] is already sorted
            int value = a[i];
            int j = i - 1;
            while (j >= 0 && a[j] > value) {
                a[j + 1] = a[j];                  // make room
                j--;
                shifts++;
            }
            a[j + 1] = value;
        }
        return shifts;
    }

    public static void main(String[] args) {
        int[] a = {5, 2, 4, 6, 1, 3};
        insertionSort(a);
        System.out.println(Arrays.toString(a));   // [1, 2, 3, 4, 5, 6]

        System.out.println(insertionSort(new int[] {1, 2, 4, 3, 5}));  // 1: nearly sorted
        System.out.println(insertionSort(new int[] {5, 4, 3, 2, 1}));  // 10: reversed is the worst case, n(n-1)/2
    }
}
