package algorithms.sorting.examples;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Merge sort: split, sort both halves, merge. Halving gives log n levels, and each level merges all n elements, so
 * it's O(n log n) whatever the input. It needs O(n) extra memory.
 *
 * It's stable because of one character: on a tie, <= takes from the LEFT half first.
 *
 * mergeSort returns new arrays: simplest to read. sort works on the original list, with a Comparator and
 * one shared scratch array.
 */
public final class MergeSortExample {

    static int[] mergeSort(int[] a) {
        if (a.length <= 1) {
            return a;                                   // base case: already sorted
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
        while (l < left.length) {                       // one side has run out: copy the rest of the other
            merged[k++] = left[l++];
        }
        while (r < right.length) {
            merged[k++] = right[r++];
        }
        return merged;
    }

    static <T> void sort(T[] a, Comparator<? super T> comparator) {
        sort(a, a.clone(), 0, a.length - 1, comparator); // one scratch array, made once
    }

    private static <T> void sort(T[] a, T[] scratch, int low, int high, Comparator<? super T> comparator) {
        if (low >= high) {
            return;
        }
        int mid = low + (high - low) / 2;
        sort(a, scratch, low, mid, comparator);
        sort(a, scratch, mid + 1, high, comparator);
        System.arraycopy(a, low, scratch, low, high - low + 1); // copy both halves, then merge back into a
        int l = low;
        int r = mid + 1;
        for (int k = low; k <= high; k++) {
            boolean takeLeft = r > high || l <= mid && comparator.compare(scratch[l], scratch[r]) <= 0;
            a[k] = takeLeft ? scratch[l++] : scratch[r++];
        }
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(mergeSort(new int[] {38, 27, 43, 3, 9}))); // [3, 9, 27, 38, 43]

        // Stable: sort by letter, then by length. Within each length, the letters stay in order.
        String[] words = {"kiwi", "fig", "plum", "date", "nut"};
        sort(words, Comparator.naturalOrder());
        sort(words, Comparator.comparingInt(String::length));
        System.out.println(Arrays.toString(words));     // [fig, nut, date, kiwi, plum]
    }
}
