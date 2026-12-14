package features.collections.questions.answers;

import java.util.HashMap;
import java.util.Map;

/**
 * Q4: Counting with a HashMap.
 *
 * Remember:
 * - getOrDefault(key, 0) avoids the null that get() returns for a missing key. (Unboxing that null to an
 *   int would throw a NullPointerException.)
 * - merge(key, 1, Integer::sum) puts 1 if the key is missing, otherwise combines the old value with 1.
 *   It's the neatest way to count.
 * - Other useful methods: putIfAbsent, computeIfAbsent (Q10), containsKey, remove.
 * - Iterate with entrySet() when you need both key and value. Iterating keySet() and calling get(key)
 *   does a second lookup for every key.
 */
public final class Q4 {

    public static void main(String[] args) {
        String[] words = "the cat and the hat and the bat".split(" ");

        Map<String, Integer> counts = new HashMap<>();
        for (String word : words) {
            counts.put(word, counts.getOrDefault(word, 0) + 1);
        }

        Map<String, Integer> merged = new HashMap<>();
        for (String word : words) {
            merged.merge(word, 1, Integer::sum);
        }

        for (Map.Entry<String, Integer> entry : merged.entrySet()) {
            System.out.println(entry.getKey() + " = " + entry.getValue());
        }
        System.out.println("same result: " + counts.equals(merged));
    }
}
