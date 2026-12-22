package algorithms.searching.examples;

/**
 * A sorted array that's been rotated, such as [60, 80, 10, 20, 40]. Cut it anywhere, and at least one half is
 * still in order. That's enough to throw away half each time: O(log n), with no duplicates.
 *
 * - inOrder(low, mid): values[low] <= values[mid].
 * - A half that's in order can be checked just by its two ends: is the target between them?
 *   If so, search there. If not, it must be in the other half.
 */
public final class RotatedArrayExample {

    /** The index of the smallest value: where the rotation starts. */
    static int smallest(int[] rotated) {
        int low = 0;
        int high = rotated.length - 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (rotated[mid] > rotated[high]) {
                low = mid + 1;                         // the drop is to the right of mid
            } else {
                high = mid;                            // mid could be the smallest itself, so keep it
            }
        }
        return low;
    }

    static boolean contains(String[] rotated, String target) {
        int low = 0;
        int high = rotated.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (rotated[mid].equals(target)) {
                return true;
            }
            if (rotated[low].compareTo(rotated[mid]) <= 0) {              // the left half is in order
                boolean inLeft = rotated[low].compareTo(target) <= 0 && target.compareTo(rotated[mid]) < 0;
                if (inLeft) {
                    high = mid - 1;
                } else {
                    low = mid + 1;
                }
            } else {                                                      // so the right half is in order
                boolean inRight = rotated[mid].compareTo(target) < 0 && target.compareTo(rotated[high]) <= 0;
                if (inRight) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
        }
        return false;
    }

    public static void main(String[] args) {
        System.out.println(smallest(new int[] {60, 80, 10, 20, 40}));     // 2
        System.out.println(smallest(new int[] {1, 2, 3}));                // 0: not rotated at all
        String[] days = {"m", "p", "t", "a", "d", "g"};
        System.out.println(contains(days, "d") + " " + contains(days, "p") + " " + contains(days, "z")); // true true false
    }
}
