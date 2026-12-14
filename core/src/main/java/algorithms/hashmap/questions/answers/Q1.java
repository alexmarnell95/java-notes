package algorithms.hashmap.questions.answers;

/**
 * Q1: How a hash map works.
 *
 *   1. key.hashCode()               -> an int, e.g. "apple" -> 93029210
 *   2. spread / reduce to a bucket   -> index = hash % buckets.length (HashMap uses hash & (n - 1))
 *   3. look in that bucket only      -> compare keys with equals() to find the exact entry
 *
 * COLLISION: two different keys land in the same bucket. That's unavoidable, since there are far more
 * possible keys than buckets. A bucket therefore holds several entries: a list (CHAINING, Q2), or the
 * entry moves to another slot (OPEN ADDRESSING, Q6).
 *
 * get/put: O(1) on AVERAGE, when the hash codes spread keys evenly and the table isn't too full (Q4).
 * Worst case: O(n), when every key collides into one bucket (Q5). Java 8+ caps that at O(log n) by
 * turning long buckets into trees.
 *
 * Equal keys MUST have equal hash codes. Otherwise two equal keys could go to different buckets, and
 * get(key) would look in the wrong bucket and miss the entry: it effectively disappears (equalshashcode Q4).
 *
 * Remember:
 * - hashCode picks the BUCKET; equals finds the ENTRY within the bucket.
 * - O(1) average depends on good hash codes and a low load factor.
 */
public final class Q1 {

    public static void main(String[] args) {
        for (String key : new String[] {"apple", "banana", "cherry", "Aa", "BB"}) {
            int hash = key.hashCode();
            System.out.printf("%-7s hashCode %11d  -> bucket %2d of 16%n", key, hash, Math.floorMod(hash, 16));
        }
        System.out.println("\"Aa\" and \"BB\" have the same hashCode: a collision, even before reducing to 16 buckets");
    }
}
