package algorithms.heap.examples;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Two classic uses of PriorityQueue (the JDK's binary heap).
 *
 * TOP K in O(n log k): keep the k best so far. The queue's head must be the WORST of them, because that's the one a newcomer has
 * to beat. So for the k LARGEST use a MIN-heap, and for the k smallest a max-heap. Better than sorting everything (O(n log n))
 * when k is small, and it works on a stream too big to hold in memory.
 *
 * TWO HEAPS: split the values into a lower and an upper half, with the edges facing each other: a max-heap for the lower half and a
 * min-heap for the upper. The middle is always at the two heads. Each add is O(log n).
 */
public final class HeapUsesExample {

    /** The k quickest times, quickest first. */
    static List<Double> quickest(double[] times, int k) {
        PriorityQueue<Double> kept = new PriorityQueue<>(Comparator.reverseOrder()); // max-heap: slowest at the head
        for (double time : times) {
            if (kept.size() < k) {
                kept.offer(time);
            } else if (time < kept.peek()) {                    // beats the slowest we have
                kept.poll();
                kept.offer(time);
            }
        }
        List<Double> result = new ArrayList<>(kept);            // in heap order...
        Collections.sort(result);                               // ...so sort the few that are left
        return result;
    }

    /** Splits house prices into cheaper and dearer halves as they arrive. */
    static final class HalfWay {
        private final PriorityQueue<Integer> cheaper = new PriorityQueue<>(Comparator.reverseOrder()); // dearest of the cheap at the head
        private final PriorityQueue<Integer> dearer = new PriorityQueue<>();                           // cheapest of the dear at the head

        void add(int price) {
            cheaper.offer(price);
            dearer.offer(cheaper.poll());                       // pass the biggest across, so every cheap one <= every dear one
            if (dearer.size() > cheaper.size()) {
                cheaper.offer(dearer.poll());                   // rebalance: cheaper has the same number, or one more
            }
        }

        /** The two values either side of the middle. With an odd number of prices, both are the middle one. */
        String middle() {
            int low = cheaper.peek();
            int high = cheaper.size() > dearer.size() ? low : dearer.peek();
            return low + ".." + high + " median " + (low + high) / 2.0;   // / 2.0, not / 2
        }
    }

    public static void main(String[] args) {
        System.out.println(quickest(new double[] {12.1, 10.4, 15.0, 9.8, 11.2}, 2));   // [9.8, 10.4]

        HalfWay prices = new HalfWay();
        for (int price : new int[] {200, 100, 350, 120}) {
            prices.add(price);
            System.out.println(prices.middle());
        }
        // 200..200 median 200.0
        // 100..200 median 150.0
        // 200..200 median 200.0
        // 120..200 median 160.0
    }
}
