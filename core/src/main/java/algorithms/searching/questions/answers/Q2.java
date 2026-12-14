package algorithms.searching.questions.answers;

/**
 * Q2: Binary search.
 *
 * The input MUST BE SORTED. Look at the middle element: if it's the target, stop. If the target is
 * bigger, it can only be in the right half, so throw the left half away, and vice versa. Each step
 * halves the range, so the cost is O(log n).
 *
 * 1,000,000 elements: at most about 20 steps (2^20 = 1,048,576). 1 billion: about 30.
 *
 * (low + high) / 2 can OVERFLOW int when low + high > Integer.MAX_VALUE, giving a negative index.
 * low + (high - low) / 2 can't overflow. (low + high) >>> 1 also works: the unsigned shift treats the
 * overflowed sum correctly. This exact bug sat in the JDK's own binarySearch for nine years.
 *
 * Remember:
 * - Sorted input, O(log n), mid = low + (high - low) / 2.
 * - Loop while (low <= high), with high = length - 1. Move to mid + 1 or mid - 1, never to mid itself,
 *   or the loop may never end.
 * - Off-by-one errors are the classic binary search bug. Test with 0, 1 and 2 elements, and with
 *   targets at both ends.
 */
public final class Q2 {

    static int binarySearch(int[] sorted, int target) {
        int low = 0;
        int high = sorted.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sorted[mid] == target) {
                return mid;
            } else if (sorted[mid] < target) {
                low = mid + 1;       // target is in the right half
            } else {
                high = mid - 1;      // target is in the left half
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] sorted = {1, 3, 5, 7, 9, 11};
        System.out.println(binarySearch(sorted, 7));          // 3
        System.out.println(binarySearch(sorted, 1));          // 0
        System.out.println(binarySearch(sorted, 11));         // 5
        System.out.println(binarySearch(sorted, 4));          // -1
        System.out.println(binarySearch(new int[0], 4));      // -1
        System.out.println("steps for 1,000,000: " + (int) Math.ceil(Math.log(1_000_000) / Math.log(2))); // 20
    }
}
