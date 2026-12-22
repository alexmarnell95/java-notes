package algorithms.sorting.examples;

/**
 * Counting sort: count how many times each value appears, then write the values back in order. It never compares two
 * elements, so the O(n log n) limit doesn't apply: it's O(n + k), where k is the number of possible values.
 *
 * Only for whole numbers (or things that map to them) in a SMALL known range. For any int at all, the count array
 * would need 4 billion slots.
 */
public final class CountingSortExample {

    /** Sorts lower-case letters: 26 possible values. */
    static String sortLetters(String s) {
        int[] counts = new int[26];
        for (char c : s.toCharArray()) {
            counts[c - 'a']++;                        // 'a' -> 0, 'b' -> 1...
        }
        StringBuilder sorted = new StringBuilder(s.length());
        for (int i = 0; i < counts.length; i++) {
            for (int n = 0; n < counts[i]; n++) {     // each value as many times as it was counted
                sorted.append((char) ('a' + i));
            }
        }
        return sorted.toString();
    }

    public static void main(String[] args) {
        System.out.println(sortLetters("mississippi")); // iiiimppssss
    }
}
