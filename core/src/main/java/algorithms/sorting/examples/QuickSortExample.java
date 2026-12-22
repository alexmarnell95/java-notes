package algorithms.sorting.examples;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Quick sort: PARTITION around a pivot (smaller to the left, bigger to the right), then sort each side. O(n log n) on
 * average, in place, not stable (partitioning swaps elements over long distances).
 *
 * The worst case is O(n^2), when every pivot is the smallest or largest, so each step removes just one element. With
 * "always pick the last element", that's what an already-sorted array does. A RANDOM pivot makes it very unlikely
 * for any input.
 *
 * Two ways to partition: Lomuto (simple, one index scans) and Hoare (two indexes meet, fewer swaps).
 */
public final class QuickSortExample {

    static void quickSort(String[] a, int low, int high) {
        if (low >= high) {
            return;
        }
        swap(a, ThreadLocalRandom.current().nextInt(low, high + 1), high); // random pivot, moved to the end
        String pivot = a[high];
        int boundary = low;                           // everything before this is smaller than the pivot
        for (int i = low; i < high; i++) {
            if (a[i].compareTo(pivot) < 0) {
                swap(a, i, boundary++);
            }
        }
        swap(a, boundary, high);                      // the pivot goes between them: its final place
        quickSort(a, low, boundary - 1);
        quickSort(a, boundary + 1, high);
    }

    private static void swap(String[] a, int i, int j) {
        String saved = a[i];
        a[i] = a[j];
        a[j] = saved;
    }

    static void quickSortHoare(int[] a, int low, int high) {
        if (low >= high) {
            return;
        }
        int pivot = a[low + (high - low) / 2];        // middle element: fine for sorted input
        int i = low;
        int j = high;
        while (i <= j) {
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
        quickSortHoare(a, low, j);
        quickSortHoare(a, i, high);
    }

    public static void main(String[] args) {
        String[] words = {"pear", "fig", "apple", "kiwi", "fig"};
        quickSort(words, 0, words.length - 1);
        System.out.println(Arrays.toString(words));   // [apple, fig, fig, kiwi, pear]

        int[] a = {10, 80, 30, 90, 40, 50, 70};
        quickSortHoare(a, 0, a.length - 1);
        System.out.println(Arrays.toString(a));       // [10, 30, 40, 50, 70, 80, 90]
    }
}
