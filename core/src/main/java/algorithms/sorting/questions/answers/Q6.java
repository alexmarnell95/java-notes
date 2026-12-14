package algorithms.sorting.questions.answers;

import java.util.Arrays;
import java.util.Random;

/**
 * Q6: Counting sort.
 *
 * When the values are small integers in a known range 0..k, COUNT how many times each value appears,
 * then write each value out `count` times. O(n + k) time, O(k) extra memory.
 *
 * It beats O(n log n) because it never COMPARES elements. It uses the values directly as array indexes.
 * The O(n log n) limit only applies to comparison sorts.
 *
 * Can't use it when: the range is huge or unknown (e.g. arbitrary longs or doubles: the count array
 * would be enormous), or when sorting objects by complex keys. RADIX SORT extends the idea to larger
 * integers by sorting digit by digit.
 *
 * Remember:
 * - Counting sort: O(n + k) for small integer ranges. Ages, exam scores (0..100), bytes (0..255).
 * - Sorting objects by a small key: compute prefix sums of the counts to find each key's start position.
 *   That keeps it stable.
 */
public final class Q6 {

    static void countingSort(int[] values, int maxValue) {
        int[] counts = new int[maxValue + 1];
        for (int v : values) {
            counts[v]++;
        }
        int index = 0;
        for (int value = 0; value <= maxValue; value++) {
            for (int c = 0; c < counts[value]; c++) {
                values[index++] = value;
            }
        }
    }

    public static void main(String[] args) {
        int[] ages = new Random(1).ints(1_000_000, 0, 121).toArray();
        int[] copy = ages.clone();

        long start = System.nanoTime();
        countingSort(ages, 120);
        long counting = System.nanoTime() - start;
        start = System.nanoTime();
        Arrays.sort(copy);
        long jdk = System.nanoTime() - start;

        System.out.println("same result: " + Arrays.equals(ages, copy));
        System.out.println("first 10: " + Arrays.toString(Arrays.copyOf(ages, 10)));
        System.out.println("counting sort " + counting / 1_000_000 + " ms, Arrays.sort " + jdk / 1_000_000 + " ms");
    }
}
