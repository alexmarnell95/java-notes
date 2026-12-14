package algorithms.heap.questions.answers;

import java.util.Arrays;

/**
 * Q5: Heap sort.
 *
 * 1. Heapify the array into a MAX-heap (Q4): O(n).
 * 2. Repeat: swap the root (the largest) with the last element of the heap, shrink the heap by one, and
 *    sift the new root down. The sorted part grows from the END of the array.
 *
 * Time: O(n log n) in EVERY case (no quicksort-style worst case). Space: O(1), fully in place.
 * Not stable: the long-distance swaps reorder equal elements.
 * In practice it's slower than quicksort (it jumps around the array, so it's less cache-friendly). It's
 * used as the guaranteed fallback in introsort (C++ std::sort) when quicksort recurses too deeply.
 *
 * Remember:
 * - Heap sort: O(n log n) guaranteed, O(1) extra space, NOT stable.
 * - Ascending order needs a MAX-heap (the largest goes to the end first).
 */
public final class Q5 {

    static void heapSort(int[] a) {
        for (int i = a.length / 2 - 1; i >= 0; i--) {    // build a max-heap
            siftDown(a, i, a.length);
        }
        for (int end = a.length - 1; end > 0; end--) {
            swap(a, 0, end);                             // largest goes to its final place
            siftDown(a, 0, end);                         // restore the heap in a[0..end)
        }
    }

    private static void siftDown(int[] a, int i, int size) {
        while (true) {
            int left = 2 * i + 1;
            int largest = i;
            if (left < size && a[left] > a[largest]) {
                largest = left;
            }
            if (left + 1 < size && a[left + 1] > a[largest]) {
                largest = left + 1;
            }
            if (largest == i) {
                return;
            }
            swap(a, i, largest);
            i = largest;
        }
    }

    private static void swap(int[] a, int i, int j) {
        int tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    public static void main(String[] args) {
        int[] a = {12, 11, 13, 5, 6, 7};
        heapSort(a);
        System.out.println(Arrays.toString(a));   // [5, 6, 7, 11, 12, 13]
    }
}
