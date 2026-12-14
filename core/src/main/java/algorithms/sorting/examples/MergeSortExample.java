package algorithms.sorting.examples;

import java.util.Arrays;

/**
 * Merge sort: split, sort both halves, merge. O(n log n) always, stable, O(n) extra memory.
 */
public final class MergeSortExample {

    static int[] mergeSort(int[] a) {
        if (a.length <= 1) {
            return a;
        }
        int mid = a.length / 2;
        int[] left = mergeSort(Arrays.copyOfRange(a, 0, mid));
        int[] right = mergeSort(Arrays.copyOfRange(a, mid, a.length));

        int[] merged = new int[a.length];
        int l = 0;
        int r = 0;
        int k = 0;
        while (l < left.length && r < right.length) {
            merged[k++] = left[l] <= right[r] ? left[l++] : right[r++];
        }
        while (l < left.length) {
            merged[k++] = left[l++];
        }
        while (r < right.length) {
            merged[k++] = right[r++];
        }
        return merged;
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(mergeSort(new int[] {38, 27, 43, 3, 9, 82, 10}))); // [3, 9, 10, 27, 38, 43, 82]
    }
}
