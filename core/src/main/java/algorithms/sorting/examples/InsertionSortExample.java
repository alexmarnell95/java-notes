package algorithms.sorting.examples;

import java.util.Arrays;

/**
 * Insertion sort: shift bigger elements right and drop each value into place. O(n^2), O(n) if nearly sorted.
 */
public final class InsertionSortExample {

    static void insertionSort(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int value = a[i];
            int j = i - 1;
            while (j >= 0 && a[j] > value) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = value;
        }
    }

    public static void main(String[] args) {
        int[] a = {5, 2, 4, 6, 1, 3};
        insertionSort(a);
        System.out.println(Arrays.toString(a));   // [1, 2, 3, 4, 5, 6]
    }
}
