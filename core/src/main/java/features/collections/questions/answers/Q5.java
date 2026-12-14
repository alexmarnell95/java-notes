package features.collections.questions.answers;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Q5: The three Maps.
 *
 *   HashMap        no guaranteed order                  O(1)
 *   LinkedHashMap  insertion order (or access order)    O(1)
 *   TreeMap        sorted by key                        O(log n), with navigation methods
 *
 * Remember:
 * - TreeMap's navigation methods: floorKey/floorEntry (greatest key <= x), ceilingKey (smallest key >= x),
 *   firstKey, lastKey, headMap(x) (keys < x), tailMap(x) (keys >= x). They're ideal for ranges and bands.
 * - LinkedHashMap can keep ACCESS order: new LinkedHashMap<>(16, 0.75f, true). Overriding
 *   removeEldestEntry then turns it into an LRU cache in a few lines (compare algorithms/lrucache).
 * - HashMap allows one null key. TreeMap doesn't allow null keys, because it can't compare them.
 */
public final class Q5 {

    static Map<String, Integer> count(Map<String, Integer> target, String text) {
        for (String word : text.split(" ")) {
            target.merge(word, 1, Integer::sum);
        }
        return target;
    }

    public static void main(String[] args) {
        String text = "the cat and the hat and the bat";
        System.out.println("HashMap:       " + count(new HashMap<>(), text));
        System.out.println("LinkedHashMap: " + count(new LinkedHashMap<>(), text)); // first-seen order
        System.out.println("TreeMap:       " + count(new TreeMap<>(), text));       // alphabetical

        TreeMap<Integer, String> grades = new TreeMap<>(Map.of(0, "F", 50, "C", 70, "B", 85, "A"));
        for (int score : new int[] {42, 50, 77, 99}) {
            System.out.println(score + " -> " + grades.floorEntry(score).getValue()); // greatest boundary <= score
        }
    }
}
