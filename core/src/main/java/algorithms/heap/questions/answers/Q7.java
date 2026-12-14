package algorithms.heap.questions.answers;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Q7: Running median with two heaps.
 *
 * LOWER half in a MAX-heap (its root is the biggest of the small numbers).
 * UPPER half in a MIN-heap (its root is the smallest of the big numbers).
 * Keep the sizes equal, or let the lower half hold one extra. Then the median is either lower's root
 * (odd count) or the average of the two roots (even count). It never needs searching.
 *
 * Adding a number: push it onto lower, then move lower's root to upper (so every lower value stays <=
 * every upper value). If upper is now bigger, move its root back. A few O(log n) heap operations per number.
 *
 * Remember:
 * - Two heaps that meet in the middle = O(log n) insert, O(1) median. A classic streaming pattern.
 * - Real latency monitoring uses HdrHistogram for percentiles (see libraries), which is fixed-memory
 *   and approximate.
 */
public final class Q7 {

    private final PriorityQueue<Integer> lower = new PriorityQueue<>(Comparator.reverseOrder()); // max-heap
    private final PriorityQueue<Integer> upper = new PriorityQueue<>();                          // min-heap

    void add(int value) {
        lower.offer(value);
        upper.offer(lower.poll());              // the biggest of the lower half moves up
        if (upper.size() > lower.size()) {
            lower.offer(upper.poll());          // keep lower the same size or one bigger
        }
    }

    double median() {
        return lower.size() > upper.size() ? lower.peek() : (lower.peek() + upper.peek()) / 2.0;
    }

    public static void main(String[] args) {
        Q7 running = new Q7();
        for (int v : new int[] {5, 15, 1, 3, 8, 7, 9}) {
            running.add(v);
            System.out.println("add " + v + " -> median " + running.median());
        }
        // 5.0, 10.0, 5.0, 4.0, 5.0, 6.0, 7.0
    }
}
