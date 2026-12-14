package algorithms.searching.questions.answers;

/**
 * Q6: Search in a rotated sorted array.
 *
 * [40, 50, 60, 10, 20, 30]. Split it anywhere, and at least ONE half is normally sorted. Compare
 * sorted[low] with sorted[mid] to see which one:
 * - left half sorted (sorted[low] <= sorted[mid]): if target is within [low..mid), search left,
 *   otherwise search right.
 * - otherwise the right half is sorted: if target is within (mid..high], search right, otherwise left.
 * Still O(log n).
 *
 * Remember:
 * - Binary search only needs a way to throw half away at each step. "Sorted" is just the simplest one.
 * - With duplicates, sorted[low] == sorted[mid] doesn't tell you which half is sorted, and the worst
 *   case becomes O(n).
 */
public final class Q6 {

    static int search(int[] rotated, int target) {
        int low = 0;
        int high = rotated.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (rotated[mid] == target) {
                return mid;
            }
            if (rotated[low] <= rotated[mid]) {                          // left half is sorted
                if (rotated[low] <= target && target < rotated[mid]) {
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            } else {                                                     // right half is sorted
                if (rotated[mid] < target && target <= rotated[high]) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] rotated = {40, 50, 60, 10, 20, 30};
        for (int target : new int[] {40, 60, 10, 30, 35}) {
            System.out.println(target + " -> " + search(rotated, target)); // 0, 2, 3, 5, -1
        }
    }
}
