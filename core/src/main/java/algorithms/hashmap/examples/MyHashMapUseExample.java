package algorithms.hashmap.examples;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Using MyHashMap to count, and checking it against the JDK's. Testing your own data structure by doing the same things to a
 * trusted one, then comparing, finds mistakes you wouldn't think of testing for.
 */
public final class MyHashMapUseExample {

    public static void main(String[] args) {
        String text = "Row, row, row your boat! Gently down the stream. Row...";
        String[] words = text.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z ]", "")                       // keep only letters and spaces
                .split("\\s+");

        MyHashMap<String, Integer> mine = new MyHashMap<>();
        Map<String, Integer> jdk = new HashMap<>();
        for (String word : words) {
            Integer old = mine.get(word);                        // no merge in MyHashMap: get, then put
            mine.put(word, old == null ? 1 : old + 1);
            jdk.merge(word, 1, Integer::sum);
        }
        System.out.println(mine.get("row") + " " + jdk.get("row")); // 4 4

        boolean same = mine.size() == jdk.size();                // the size check catches extra entries
        for (Map.Entry<String, Integer> entry : jdk.entrySet()) {
            same &= entry.getValue().equals(mine.get(entry.getKey())); // equals, not ==, for Integers
        }
        System.out.println(same);                                // true
        System.out.println(mine.put(null, 7) + " " + mine.get(null) + " " + mine.containsKey(null)); // null 7 true
        mine.put("gone", null);
        System.out.println(mine.get("gone") + " " + mine.containsKey("gone")); // null true: get can't tell you, containsKey can
        System.out.println(mine.get("nope") + " " + mine.containsKey("nope")); // null false
    }
}
