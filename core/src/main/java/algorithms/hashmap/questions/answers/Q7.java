package algorithms.hashmap.questions.answers;

import java.util.HashMap;
import java.util.Map;

/**
 * Q7: Putting it together: word frequencies.
 *
 * Normalise each word (lower case, letters only), then do "get the count, add 1, put it back". With
 * java.util.HashMap, merge(word, 1, Integer::sum) does all of that in one call.
 *
 * Remember:
 * - Counting with a map is one of the most common uses of HashMap.
 * - map.merge(key, 1, Integer::sum) is the neat way to increment a count.
 * - Your own map behaves the same as the JDK's for these basic operations. The JDK's adds tree bins,
 *   hash spreading, views (keySet, entrySet) and fail-fast iterators.
 */
public final class Q7 {

    public static void main(String[] args) {
        String text = """
                The quick brown fox jumps over the lazy dog. The dog sleeps;
                the fox runs. A quick fox is a happy fox!""";

        Q4.MyHashMap<String, Integer> mine = new Q4.MyHashMap<>();
        Map<String, Integer> jdk = new HashMap<>();
        for (String raw : text.split("\\s+")) {
            String word = raw.toLowerCase().replaceAll("[^a-z]", "");
            if (word.isEmpty()) {
                continue;
            }
            Integer count = mine.get(word);
            mine.put(word, count == null ? 1 : count + 1);
            jdk.merge(word, 1, Integer::sum);
        }

        boolean same = true;
        for (Map.Entry<String, Integer> e : jdk.entrySet()) {
            same &= e.getValue().equals(mine.get(e.getKey()));
        }
        System.out.println("fox=" + mine.get("fox") + " the=" + mine.get("the") + " dog=" + mine.get("dog")); // fox=4 the=4 dog=2
        System.out.println("matches java.util.HashMap: " + same + " (" + jdk.size() + " distinct words)");
    }
}
