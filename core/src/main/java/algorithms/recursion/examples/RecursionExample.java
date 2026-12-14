package algorithms.recursion.examples;

/**
 * Recursion: a base case that stops, and a recursive case that makes the problem smaller.
 */
public final class RecursionExample {

    static int countDigits(long n) {
        if (n < 10) {
            return 1;                        // base case
        }
        return 1 + countDigits(n / 10);      // recursive case: one fewer digit
    }

    static int binarySearch(int[] sorted, int target, int low, int high) {
        if (low > high) {
            return -1;                       // base case: empty range
        }
        int mid = low + (high - low) / 2;
        if (sorted[mid] == target) {
            return mid;
        }
        return sorted[mid] < target
                ? binarySearch(sorted, target, mid + 1, high)
                : binarySearch(sorted, target, low, mid - 1);
    }

    public static void main(String[] args) {
        System.out.println(countDigits(12345));                                 // 5
        int[] sorted = {1, 3, 5, 7, 9};
        System.out.println(binarySearch(sorted, 7, 0, sorted.length - 1));      // 3
    }
}
