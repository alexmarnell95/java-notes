package algorithms.twopointers.questions.answers;

/**
 * Q6: Fixed-size sliding window: best k in a row.
 *
 * Naive: for each start, add up k elements. That's O(n * k).
 * Sliding window: compute the first window's sum once. Then, to slide one step right, ADD the element
 * entering on the right and SUBTRACT the one leaving on the left. Each step is O(1), so the total is O(n).
 *
 *   [3 1 4 1 5] 9 2 6      sum = 14
 *    3 [1 4 1 5 9] 2 6     sum = 14 - 3 + 9 = 20
 *
 * Remember:
 * - "Best/average/total of k consecutive elements" = a fixed sliding window: add the new, remove the old.
 * - Moving averages in trading and metrics work exactly like this. A queue or circular buffer holds the
 *   window's elements when you need more than the sum.
 */
public final class Q6 {

    static int bestWindow(int[] values, int k) {
        int sum = 0;
        for (int i = 0; i < k; i++) {
            sum += values[i];
        }
        int best = sum;
        int bestStart = 0;
        for (int right = k; right < values.length; right++) {
            sum += values[right] - values[right - k];   // add the new, remove the old
            if (sum > best) {
                best = sum;
                bestStart = right - k + 1;
            }
        }
        System.out.println("best window starts at day " + bestStart);
        return best;
    }

    public static void main(String[] args) {
        int[] prices = {3, 1, 4, 1, 5, 9, 2, 6, 5, 3};
        System.out.println("best total of 5 days: " + bestWindow(prices, 5)); // day 4: 5+9+2+6+5 = 27
    }
}
