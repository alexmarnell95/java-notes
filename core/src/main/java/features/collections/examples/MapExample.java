package features.collections.examples;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Map: key -> value. HashMap (fast), LinkedHashMap (insertion order), TreeMap (sorted keys).
 */
public final class MapExample {

    public static void main(String[] args) {
        Map<String, Integer> stock = new HashMap<>();
        stock.put("apples", 10);
        stock.put("pears", 4);
        stock.put("apples", 12);                               // replaces the old value
        System.out.println(stock.get("apples"));               // 12
        System.out.println(stock.get("plums"));                // null: missing
        System.out.println(stock.getOrDefault("plums", 0));    // 0
        stock.merge("pears", 1, Integer::sum);                 // add 1 to the existing value
        stock.putIfAbsent("plums", 7);

        for (Map.Entry<String, Integer> entry : new TreeMap<>(stock).entrySet()) { // sorted by key
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }

        Map<String, List<String>> groups = new HashMap<>();
        groups.computeIfAbsent("fruit", k -> new ArrayList<>()).add("apple"); // map of lists
        groups.computeIfAbsent("fruit", k -> new ArrayList<>()).add("pear");
        System.out.println(groups);                            // {fruit=[apple, pear]}
    }
}
