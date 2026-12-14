package algorithms.queue.questions.answers;

/**
 * Q6: A moving average with a circular buffer.
 *
 * A primitive double[] of size N holds the last N prices, plus a running SUM. Each new price replaces
 * the OLDEST one in the buffer: subtract the old value from the sum, add the new one, overwrite the
 * slot, and move the index on. O(1) per price, and no allocation after construction, so no garbage.
 * (This is a fixed sliding window, as in twopointers Q6, with the window kept in a ring.)
 *
 * Remember:
 * - Primitive arrays plus a running total = O(1) and garbage-free. Typical low-latency style.
 * - Until N prices have arrived, divide by the count so far, not by N.
 * - Floating-point drift: after millions of updates the running sum can wander slightly. Recompute it
 *   from the buffer now and then, if exactness matters.
 */
public final class Q6 {

    static final class MovingAverage {
        private final double[] window;
        private int next;
        private int count;
        private double sum;

        MovingAverage(int size) {
            window = new double[size];
        }

        double add(double price) {
            if (count == window.length) {
                sum -= window[next];             // drop the oldest price
            } else {
                count++;
            }
            window[next] = price;
            sum += price;
            next = (next + 1) % window.length;
            return sum / count;
        }
    }

    public static void main(String[] args) {
        MovingAverage average = new MovingAverage(3);
        for (double price : new double[] {10, 20, 30, 40, 50}) {
            System.out.printf("price %.0f -> average of last 3: %.2f%n", price, average.add(price));
        }
        // 10.00, 15.00, 20.00, 30.00, 40.00
    }
}
