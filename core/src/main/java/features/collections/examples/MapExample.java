package features.collections.examples;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Map: key -> value, with unique keys. Map does NOT extend Collection (List, Set and Queue do).
 *
 *   Type           Iteration order              get/put     Null key?
 *   HashMap        no guaranteed order          O(1)        one allowed
 *   LinkedHashMap  insertion order              O(1)        one allowed
 *   TreeMap        sorted by key                O(log n)    no: it can't compare null
 *
 * Use HashMap by default, LinkedHashMap to keep insertion order, and TreeMap for sorted keys or ranges.
 */
public final class MapExample {

    public static void main(String[] args) {
        basics();
        counting();
        looping();
        threeMaps();
        treeMapNavigation();
        mapOfCollections();
    }

    static void basics() {
        Map<String, Integer> stock = new HashMap<>();
        stock.put("apples", 10);
        stock.put("apples", 12);                               // same key: replaces the old value
        stock.putIfAbsent("apples", 99);                       // does nothing: the key is already there
        System.out.println(stock.get("apples"));               // 12
        System.out.println(stock.get("plums"));                // null: missing
        // int plums = stock.get("plums");                     // NullPointerException: unboxes null to an int
        System.out.println(stock.getOrDefault("plums", 0));    // 0: the safe way
        System.out.println(stock.containsKey("plums"));        // false
        stock.remove("apples");
        System.out.println(stock);                             // {}
    }

    /** Two ways to add 1 to a key's count, whether or not the key is there yet. */
    static void counting() {
        Map<Character, Integer> letters = new TreeMap<>();
        for (char c : "banana".toCharArray()) {
            letters.put(c, letters.getOrDefault(c, 0) + 1);    // read the old count (or 0), then write it back
        }
        System.out.println(letters);                           // {a=3, b=1, n=2}

        Map<Character, Integer> merged = new TreeMap<>();
        for (char c : "banana".toCharArray()) {
            merged.merge(c, 1, Integer::sum);                  // missing: put 1. Present: sum(old, 1)
        }
        System.out.println(merged);                            // {a=3, b=1, n=2}
    }

    /** A Map has no get(index), so loop over its entries. */
    static void looping() {
        Map<String, Integer> ages = new TreeMap<>(Map.of("Ann", 31, "Ben", 25)); // Map.of is immutable, so copy it

        for (Map.Entry<String, Integer> entry : ages.entrySet()) {   // the usual way: key and value together
            System.out.println(entry.getKey() + " is " + entry.getValue());
        }

        ages.forEach((name, age) -> System.out.println(name + " is " + age)); // shortest

        Iterator<Map.Entry<String, Integer>> it = ages.entrySet().iterator(); // when you need to remove as you go
        while (it.hasNext()) {
            if (it.next().getValue() < 30) {
                it.remove();
            }
        }
        System.out.println(ages);                              // {Ann=31}
        System.out.println(ages.keySet() + " " + ages.values()); // [Ann] [31]: just the keys, just the values
    }

    /** The same entries in each type: only the order differs. */
    static void threeMaps() {
        System.out.println(fill(new HashMap<>()));             // no guaranteed order: don't rely on it
        System.out.println(fill(new LinkedHashMap<>()));       // {pear=1, fig=2, apple=3, banana=4}
        System.out.println(fill(new TreeMap<>()));             // {apple=3, banana=4, fig=2, pear=1}
    }

    /** Taking the Map interface as the parameter lets the caller choose the implementation. */
    static Map<String, Integer> fill(Map<String, Integer> target) {
        target.put("pear", 1);
        target.put("fig", 2);
        target.put("apple", 3);
        target.put("banana", 4);
        return target;
    }

    /** Declare it as TreeMap, not Map: these methods aren't on the Map interface. */
    static void treeMapNavigation() {
        TreeMap<Integer, String> parcelSizes = new TreeMap<>();   // minimum weight in kg -> size
        parcelSizes.put(0, "small");
        parcelSizes.put(5, "medium");
        parcelSizes.put(20, "large");

        System.out.println(parcelSizes.floorEntry(12));        // 5=medium: greatest key <= 12
        System.out.println(parcelSizes.floorEntry(12).getValue()); // medium
        System.out.println(parcelSizes.floorEntry(5).getValue());  // medium: an exact match counts
        System.out.println(parcelSizes.floorEntry(-1));        // null: no key is small enough
        System.out.println(parcelSizes.ceilingKey(12));        // 20: smallest key >= 12
        System.out.println(parcelSizes.firstKey() + " " + parcelSizes.lastKey()); // 0 20
        System.out.println(parcelSizes.headMap(5) + " " + parcelSizes.tailMap(5)); // {0=small} {5=medium, 20=large}
    }

    /** computeIfAbsent creates the inner collection the first time a key is seen, and returns it every time. */
    static void mapOfCollections() {
        Map<String, List<String>> lists = new HashMap<>();
        lists.computeIfAbsent("fruit", k -> new ArrayList<>()).add("pear");
        lists.computeIfAbsent("fruit", k -> new ArrayList<>()).add("apple");
        lists.computeIfAbsent("fruit", k -> new ArrayList<>()).add("pear");
        System.out.println(lists);                             // {fruit=[pear, apple, pear]}

        Map<String, Set<String>> sets = new TreeMap<>();       // sorted keys, each with sorted, unique values
        sets.computeIfAbsent("veg", k -> new TreeSet<>()).add("leek");
        sets.computeIfAbsent("fruit", k -> new TreeSet<>()).add("pear");
        sets.computeIfAbsent("fruit", k -> new TreeSet<>()).add("apple");
        sets.computeIfAbsent("fruit", k -> new TreeSet<>()).add("pear");
        System.out.println(sets);                              // {fruit=[apple, pear], veg=[leek]}
    }
}
