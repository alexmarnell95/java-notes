package algorithms.heap.examples;

import java.util.Arrays;

/**
 * Heap sort: turn the array into a MAX-heap, then repeatedly swap the root (the biggest) with the last element of the heap, make
 * the heap one smaller, and sift the new root down. The sorted part grows from the right, which is why it's a max-heap.
 *
 * O(n log n) in every case and O(1) extra memory, but NOT stable, and usually slower than quick sort: it jumps around the array,
 * which is bad for the CPU's cache.
 */
public final class HeapSortExample {

    static void heapSort(String[] a) {
        for (int i = a.length / 2 - 1; i >= 0; i--) {      // build the heap: O(n)
            siftDown(a, i, a.length);
        }
        for (int end = a.length - 1; end > 0; end--) {
            swap(a, 0, end);                               // the biggest goes to its final place
            siftDown(a, 0, end);                           // `end` is now outside the heap
        }
    }

    private static void siftDown(String[] a, int i, int size) {
        while (2 * i + 1 < size) {
            int child = 2 * i + 1;
            if (child + 1 < size && a[child + 1].compareTo(a[child]) > 0) {
                child++;                                   // the BIGGER child
            }
            if (a[i].compareTo(a[child]) >= 0) {
                return;
            }
            swap(a, i, child);
            i = child;
        }
    }

    private static void swap(String[] a, int i, int j) {
        String saved = a[i];
        a[i] = a[j];
        a[j] = saved;
    }

    public static void main(String[] args) {
        String[] words = {"plum", "fig", "apple", "pear", "kiwi"};
        heapSort(words);
        System.out.println(Arrays.toString(words));        // [apple, fig, kiwi, pear, plum]
    }
}
