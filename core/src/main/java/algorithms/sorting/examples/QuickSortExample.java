package algorithms.sorting.examples;

import java.util.Arrays;

/**
 * Quick sort: partition around a pivot, then sort each side. O(n log n) average, in place, not stable.
 */
public final class QuickSortExample {

    static void quickSort(int[] a, int low, int high) {
        if (low >= high) {
            return;
        }
        int pivot = a[low + (high - low) / 2];        // middle element as the pivot
        int i = low;
        int j = high;
        while (i <= j) {                              // Hoare-style partition
            while (a[i] < pivot) {
                i++;
            }
            while (a[j] > pivot) {
                j--;
            }
            if (i <= j) {
                int tmp = a[i];
                a[i] = a[j];
                a[j] = tmp;
                i++;
                j--;
            }
        }
        quickSort(a, low, j);
        quickSort(a, i, high);
    }

    public static void main(String[] args) {
        int[] a = {10, 80, 30, 90, 40, 50, 70};
        quickSort(a, 0, a.length - 1);
        System.out.println(Arrays.toString(a));   // [10, 30, 40, 50, 70, 80, 90]
    }
}
