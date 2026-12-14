package algorithms.searching.questions.answers;

/**
 * Q1: Linear search.
 *
 * Check each element in turn until one matches.
 * Best case O(1) (the first element), worst case O(n) (last or missing), average O(n).
 *
 * The right choice when: the data is UNSORTED and you only search once or twice (sorting first costs
 * O(n log n)), or the array is small. For tiny arrays (tens of elements), a linear scan is often FASTER
 * than binary search: it's simple, the CPU predicts it well, and it reads memory in order.
 *
 * Remember:
 * - Linear search works on any data. Binary search needs sorted data.
 * - The JDK equivalents are List.indexOf and contains: O(n) for lists.
 */
public final class Q1 {

    static int indexOf(int[] values, int target) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == target) {
                return i;
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        int[] values = {7, 3, 9, 3, 1};
        System.out.println(indexOf(values, 3));   // 1 (the first match)
        System.out.println(indexOf(values, 1));   // 4
        System.out.println(indexOf(values, 42));  // -1
    }
}
