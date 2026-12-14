package algorithms.heap.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * Q6: Top k with PriorityQueue.
 *
 * Keep a MIN-heap holding the k largest values seen so far. Its root is the SMALLEST of those k: the
 * one to beat. For each new value, if it's bigger than the root, replace the root. At the end, the heap
 * holds the top k.
 * A min-heap for the largest because you need quick access to the WEAKEST member of the top k, the one
 * to throw out.
 *
 * Cost: O(n log k) time and O(k) memory. With k = 3 and n = 1,000,000 that's almost linear, and only 3
 * values are held. Sorting everything is O(n log n) time with O(n) memory. Streaming data can't be
 * sorted at all, but the heap works as the values arrive.
 *
 * Remember:
 * - Top-k LARGEST -> min-heap of size k. Top-k SMALLEST -> max-heap of size k.
 * - new PriorityQueue<>() is a min-heap. new PriorityQueue<>(Comparator.reverseOrder()) is a max-heap.
 */
public final class Q6 {

    static List<Long> topK(long[] values, int k) {
        PriorityQueue<Long> heap = new PriorityQueue<>();      // min-heap
        for (long v : values) {
            if (heap.size() < k) {
                heap.offer(v);
            } else if (v > heap.peek()) {
                heap.poll();                                   // drop the weakest of the top k
                heap.offer(v);
            }
        }
        List<Long> result = new ArrayList<>(heap);
        result.sort(null);
        return result.reversed();
    }

    public static void main(String[] args) {
        long[] tradeSizes = new Random(1).longs(1_000_000, 1, 1_000_000_000L).toArray();
        long start = System.nanoTime();
        List<Long> top = topK(tradeSizes, 3);
        long heapMs = (System.nanoTime() - start) / 1_000_000;

        long[] copy = tradeSizes.clone();
        start = System.nanoTime();
        java.util.Arrays.sort(copy);
        long sortMs = (System.nanoTime() - start) / 1_000_000;

        System.out.println("top 3 (heap):  " + top + " in " + heapMs + " ms");
        System.out.println("top 3 (sort):  [" + copy[copy.length - 1] + ", " + copy[copy.length - 2] + ", "
                + copy[copy.length - 3] + "] in " + sortMs + " ms");
    }
}
