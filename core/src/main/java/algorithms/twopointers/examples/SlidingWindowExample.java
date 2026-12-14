package algorithms.twopointers.examples;

/**
 * Sliding window: the smallest window whose sum is at least a target. Expand right, shrink left.
 */
public final class SlidingWindowExample {

    static int shortestWindowWithSum(int[] values, int target) {
        int left = 0;
        int sum = 0;
        int best = Integer.MAX_VALUE;
        for (int right = 0; right < values.length; right++) {
            sum += values[right];                    // expand
            while (sum >= target) {                  // shrink while still valid
                best = Math.min(best, right - left + 1);
                sum -= values[left++];
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    public static void main(String[] args) {
        System.out.println(shortestWindowWithSum(new int[] {2, 3, 1, 2, 4, 3}, 7)); // 2 ([4, 3])
    }
}
