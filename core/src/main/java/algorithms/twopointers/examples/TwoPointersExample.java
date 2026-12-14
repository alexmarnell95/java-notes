package algorithms.twopointers.examples;

/**
 * Two pointers from both ends of a sorted array: find a pair with a given sum in O(n).
 */
public final class TwoPointersExample {

    static boolean hasPairWithSum(int[] sorted, int target) {
        int left = 0;
        int right = sorted.length - 1;
        while (left < right) {
            int sum = sorted[left] + sorted[right];
            if (sum == target) {
                return true;
            }
            if (sum < target) {
                left++;          // need a bigger sum
            } else {
                right--;         // need a smaller sum
            }
        }
        return false;
    }

    public static void main(String[] args) {
        int[] sorted = {1, 2, 4, 7, 11, 15};
        System.out.println(hasPairWithSum(sorted, 15));  // true (4 + 11)
        System.out.println(hasPairWithSum(sorted, 10));  // false
    }
}
