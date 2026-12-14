package algorithms.sorting.questions.answers;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Q5: Quick sort.
 *
 * Pick a PIVOT. PARTITION the array so everything smaller is to its left and everything bigger is to
 * its right. The pivot is now in its final place. Then recursively sort the two sides.
 * Unlike merge sort, the work happens BEFORE recursing, and no merge or extra array is needed.
 *
 * Worst case O(n^2): when the pivot is always the smallest or largest element, one side is empty, and
 * each step only removes one element. With "last element as pivot", ALREADY SORTED input does exactly
 * this. Sorted input is very common in practice.
 * A RANDOM pivot makes the bad case extremely unlikely for any input: the expected time is O(n log n).
 * (Other options: median-of-three, or dual pivots like the JDK.)
 * Not stable: partitioning swaps elements over long distances.
 *
 * Remember:
 * - Quick sort: O(n log n) on average, O(n^2) worst case, in place, not stable. Usually the fastest in practice.
 * - Never use a fixed first/last pivot on data that might be sorted.
 * - Also: recurse into the SMALLER side and loop on the bigger one, to keep the stack at O(log n).
 */
public final class Q5 {

    static void quickSort(int[] a) {
        quickSort(a, 0, a.length - 1);
    }

    private static void quickSort(int[] a, int low, int high) {
        if (low >= high) {
            return;
        }
        int p = partition(a, low, high);
        quickSort(a, low, p - 1);
        quickSort(a, p + 1, high);
    }

    /** Lomuto partition with a random pivot. Returns the pivot's final index. */
    private static int partition(int[] a, int low, int high) {
        swap(a, ThreadLocalRandom.current().nextInt(low, high + 1), high);  // random pivot, moved to the end
        int pivot = a[high];
        int smaller = low;                         // a[low..smaller-1] are < pivot
        for (int i = low; i < high; i++) {
            if (a[i] < pivot) {
                swap(a, i, smaller++);
            }
        }
        swap(a, smaller, high);                    // put the pivot between the two parts
        return smaller;
    }

    private static void swap(int[] a, int i, int j) {
        int tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    public static void main(String[] args) {
        int[] a = {10, 80, 30, 90, 40, 50, 70};
        quickSort(a);
        System.out.println(Arrays.toString(a));   // [10, 30, 40, 50, 70, 80, 90]

        int[] sorted = java.util.stream.IntStream.range(0, 100_000).toArray();
        long start = System.nanoTime();
        quickSort(sorted);                         // fine with a random pivot; a last-element pivot would be O(n^2)
        System.out.println("100,000 already-sorted ints in " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
