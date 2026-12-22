package algorithms.sorting.examples;

import java.util.Arrays;

/**
 * Bubble sort: swap neighbours that are in the wrong order, and repeat. After each pass, the biggest remaining value
 * has "bubbled" to the end, so the next pass can stop one earlier. If a pass makes no swaps, it's sorted: stop.
 *
 *   Sort        Best         Average      Worst        Extra memory   Stable?
 *   Bubble      O(n)         O(n^2)       O(n^2)       O(1)           yes
 *   Insertion   O(n)         O(n^2)       O(n^2)       O(1)           yes
 *   Merge       O(n log n)   O(n log n)   O(n log n)   O(n)           yes
 *   Quick       O(n log n)   O(n log n)   O(n^2)       O(log n)       no
 *
 * STABLE: equal elements keep their original order. IN-PLACE: needs (almost) no extra memory.
 * COMPARISON SORT: only compares elements. None can beat O(n log n) on average.
 */
public final class BubbleSortExample {

    static int bubbleSort(String[] words) {
        int swaps = 0;
        boolean swapped = true;
        for (int end = words.length - 1; end > 0 && swapped; end--) {
            swapped = false;
            for (int i = 0; i < end; i++) {
                if (words[i].compareTo(words[i + 1]) > 0) {      // > and not >= : equal elements stay put, so it's stable
                    String saved = words[i];
                    words[i] = words[i + 1];
                    words[i + 1] = saved;
                    swapped = true;
                    swaps++;
                }
            }
        }
        return swaps;
    }

    public static void main(String[] args) {
        String[] words = {"pear", "fig", "apple", "kiwi"};
        System.out.println(bubbleSort(words) + " swaps: " + Arrays.toString(words)); // 4 swaps: [apple, fig, kiwi, pear]
        System.out.println(bubbleSort(words) + " swaps");        // 0 swaps: already sorted, so one pass is enough
    }
}
