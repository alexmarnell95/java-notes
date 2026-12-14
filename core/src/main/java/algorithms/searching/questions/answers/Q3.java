package algorithms.searching.questions.answers;

/**
 * Q3: First and last occurrence.
 *
 * When you find the target, DON'T stop: remember the index, then keep searching to the left (for the
 * first occurrence) or to the right (for the last). Still O(log n).
 * count = last - first + 1. That's O(log n), however many copies there are.
 *
 * Remember:
 * - "Keep going after a match" turns binary search into lower bound / upper bound. These are the
 *   building blocks for range queries ("how many values between 10 and 20?").
 * - A linear scan outwards from any match would be O(n) in the worst case (all values equal).
 */
public final class Q3 {

    static int first(int[] sorted, int target) {
        int low = 0;
        int high = sorted.length - 1;
        int result = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sorted[mid] == target) {
                result = mid;
                high = mid - 1;          // look for an earlier one
            } else if (sorted[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    static int last(int[] sorted, int target) {
        int low = 0;
        int high = sorted.length - 1;
        int result = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sorted[mid] == target) {
                result = mid;
                low = mid + 1;           // look for a later one
            } else if (sorted[mid] < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    static int count(int[] sorted, int target) {
        int first = first(sorted, target);
        return first == -1 ? 0 : last(sorted, target) - first + 1;
    }

    public static void main(String[] args) {
        int[] sorted = {1, 2, 2, 2, 3, 5};
        System.out.println("first 2: " + first(sorted, 2));   // 1
        System.out.println("last 2:  " + last(sorted, 2));    // 3
        System.out.println("count 2: " + count(sorted, 2));   // 3
        System.out.println("count 4: " + count(sorted, 4));   // 0
    }
}
