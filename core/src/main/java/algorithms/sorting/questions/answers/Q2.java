package algorithms.sorting.questions.answers;

import java.util.Arrays;

/**
 * Q2: Bubble sort.
 *
 * Walk through the array swapping neighbours that are in the wrong order. After each pass, the largest
 * remaining element has "bubbled" to the end, so each pass can stop one place earlier.
 * Early exit: a pass with NO swaps means the array is sorted. On sorted input that's one pass: O(n).
 *
 * Remember:
 * - O(n^2) on average, so only for teaching. Never in real code.
 * - The early exit is the only thing that makes it O(n) in the best case.
 */
public final class Q2 {

    static int bubbleSort(int[] a) {
        int passes = 0;
        for (int end = a.length - 1; end > 0; end--) {
            passes++;
            boolean swapped = false;
            for (int i = 0; i < end; i++) {
                if (a[i] > a[i + 1]) {
                    int tmp = a[i];
                    a[i] = a[i + 1];
                    a[i + 1] = tmp;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;                       // already sorted
            }
        }
        return passes;
    }

    public static void main(String[] args) {
        int[] random = {5, 1, 4, 2, 8};
        bubbleSort(random);
        System.out.println(Arrays.toString(random));                                  // [1, 2, 4, 5, 8]
        System.out.println("sorted input passes:   " + bubbleSort(new int[] {1, 2, 3, 4, 5, 6})); // 1
        System.out.println("reversed input passes: " + bubbleSort(new int[] {6, 5, 4, 3, 2, 1})); // 5
    }
}
