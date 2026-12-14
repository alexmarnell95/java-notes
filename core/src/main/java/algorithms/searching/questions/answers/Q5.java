package algorithms.searching.questions.answers;

/**
 * Q5: Binary search on the answer: integer square root.
 *
 * Instead of searching an array, search the RANGE OF POSSIBLE ANSWERS, 0..n. For a candidate x, the
 * question "is x * x <= n?" is true for every x up to the answer, then false for ever after. Binary
 * search finds the last x where it's true.
 *
 * Required property: the condition must be MONOTONIC: true, true, ..., true, false, false. If it
 * flipped back and forth, throwing half of the range away wouldn't be safe.
 *
 * Remember:
 * - "Find the smallest/largest x such that condition(x)" with a monotonic condition is a binary search,
 *   even with no array. Examples: minimum capacity to ship in D days, first bad build (git bisect).
 * - Watch overflow: mid * mid overflows a long for big mids, so compare mid <= n / mid instead.
 */
public final class Q5 {

    static long floorSqrt(long n) {
        if (n < 0) {
            throw new IllegalArgumentException("negative: " + n);
        }
        if (n < 2) {
            return n;
        }
        long low = 1;
        long high = n / 2;          // sqrt(n) <= n / 2 for n >= 4, and works for 2 and 3 too
        long answer = 1;
        while (low <= high) {
            long mid = low + (high - low) / 2;
            if (mid <= n / mid) {   // mid * mid <= n, without overflow
                answer = mid;       // mid works; try bigger
                low = mid + 1;
            } else {
                high = mid - 1;     // too big
            }
        }
        return answer;
    }

    public static void main(String[] args) {
        for (long n : new long[] {0, 1, 8, 9, 10, 1_000_000, Long.MAX_VALUE}) {
            System.out.println("floorSqrt(" + n + ") = " + floorSqrt(n) + "   Math.sqrt: " + (long) Math.sqrt(n));
        }
    }
}
