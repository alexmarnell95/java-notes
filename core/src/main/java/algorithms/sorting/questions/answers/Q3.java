package algorithms.sorting.questions.answers;

import java.util.Arrays;
import java.util.stream.IntStream;

/**
 * Q3: Insertion sort.
 *
 * Like sorting playing cards in your hand: take the next element and shift the larger sorted elements
 * one place right until its spot is found. The left part is always sorted.
 *
 * Comparisons: sorted input about n (each element is checked once and is already in place), reversed
 * about n^2 / 2. NEARLY sorted input is close to O(n), because each element only moves a few places.
 *
 * Libraries use it for small arrays (TimSort and the JDK quicksort switch to it below about 32-48
 * elements). It has very low overhead, is cache-friendly, is stable, and works in place, so for small
 * n it beats the O(n log n) algorithms.
 *
 * Remember:
 * - Insertion sort: O(n^2) worst case, but O(n) on (nearly) sorted data, and the best choice for tiny arrays.
 * - It's "adaptive": the more sorted the input, the faster it runs.
 */
public final class Q3 {

    static long insertionSort(int[] a) {
        long comparisons = 0;
        for (int i = 1; i < a.length; i++) {
            int value = a[i];
            int j = i - 1;
            while (j >= 0) {
                comparisons++;
                if (a[j] <= value) {
                    break;
                }
                a[j + 1] = a[j];             // shift the bigger element right
                j--;
            }
            a[j + 1] = value;                // drop the value into the gap
        }
        return comparisons;
    }

    public static void main(String[] args) {
        int[] small = {5, 2, 4, 6, 1, 3};
        insertionSort(small);
        System.out.println(Arrays.toString(small));                              // [1, 2, 3, 4, 5, 6]

        int[] sorted = IntStream.range(0, 1000).toArray();
        int[] nearly = sorted.clone();
        nearly[10] = 500;
        nearly[500] = 10;                                                         // one pair swapped
        int[] reversed = IntStream.range(0, 1000).map(i -> 999 - i).toArray();
        System.out.println("sorted:   " + insertionSort(sorted) + " comparisons");   // 999
        System.out.println("nearly:   " + insertionSort(nearly) + " comparisons");   // about 2,000
        System.out.println("reversed: " + insertionSort(reversed) + " comparisons"); // 499,500
    }
}
