package algorithms.sorting.questions.answers;

import java.util.Arrays;

/**
 * Q4: Merge sort.
 *
 * DIVIDE AND CONQUER: split the array in half, sort each half (recursively), then MERGE the two sorted
 * halves by repeatedly taking the smaller front element.
 *
 * O(n log n) always: there are log n levels of splitting, and each level merges n elements in total,
 * whatever the input looks like.
 * Extra memory: O(n) for the temporary array used when merging. That's its main downside.
 * Stable: yes, as long as the merge takes from the LEFT half when the values are equal (<=, not <).
 *
 * Remember:
 * - Merge sort: guaranteed O(n log n), stable, O(n) extra memory.
 * - Use `<=` when merging to keep it stable.
 * - Allocate the temporary buffer ONCE and pass it down, rather than once per merge.
 */
public final class Q4 {

    static void mergeSort(int[] a) {
        mergeSort(a, new int[a.length], 0, a.length - 1);
    }

    private static void mergeSort(int[] a, int[] tmp, int low, int high) {
        if (low >= high) {
            return;                              // 0 or 1 elements: already sorted
        }
        int mid = low + (high - low) / 2;
        mergeSort(a, tmp, low, mid);
        mergeSort(a, tmp, mid + 1, high);
        merge(a, tmp, low, mid, high);
    }

    private static void merge(int[] a, int[] tmp, int low, int mid, int high) {
        System.arraycopy(a, low, tmp, low, high - low + 1);
        int left = low;
        int right = mid + 1;
        for (int k = low; k <= high; k++) {
            if (left > mid) {
                a[k] = tmp[right++];             // left half used up
            } else if (right > high) {
                a[k] = tmp[left++];              // right half used up
            } else if (tmp[left] <= tmp[right]) {
                a[k] = tmp[left++];              // <= keeps it stable
            } else {
                a[k] = tmp[right++];
            }
        }
    }

    public static void main(String[] args) {
        int[] a = {38, 27, 43, 3, 9, 82, 10};
        mergeSort(a);
        System.out.println(Arrays.toString(a));  // [3, 9, 10, 27, 38, 43, 82]

        int[] big = new java.util.Random(1).ints(1_000_000).toArray();
        int[] copy = big.clone();
        mergeSort(big);
        Arrays.sort(copy);
        System.out.println("matches Arrays.sort on 1,000,000 ints: " + Arrays.equals(big, copy));
    }
}
