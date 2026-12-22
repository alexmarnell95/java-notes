package features.collections.examples;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * The four main collection types, and when to choose each:
 *
 *   List   ordered, indexed, duplicates allowed     steps in a recipe, search results in order
 *   Set    no duplicates                            the countries a user has visited
 *   Map    key -> value, unique keys                a price for each product code
 *   Queue  elements wait to be processed in turn    print jobs, support tickets
 *
 * List, Set and Queue extend Collection (add, remove, size, contains, stream, for-each).
 * Map does NOT: it holds pairs. Its keySet(), values() and entrySet() give you Collections.
 */
public final class CollectionTypesExample {

    public static void main(String[] args) {
        List<String> steps = new ArrayList<>(List.of("mix", "bake", "mix"));
        System.out.println(steps + ", second: " + steps.get(1));   // [mix, bake, mix], second: bake

        Set<String> countries = new HashSet<>();
        countries.add("Peru");
        countries.add("Peru");                                     // ignored: already there
        System.out.println(countries);                             // [Peru]

        Map<String, Double> prices = new HashMap<>();
        prices.put("P-100", 9.99);
        System.out.println(prices.get("P-100"));                   // 9.99

        Queue<String> tickets = new ArrayDeque<>();
        tickets.offer("ticket 1");
        tickets.offer("ticket 2");
        System.out.println(tickets.poll() + ", left: " + tickets); // ticket 1, left: [ticket 2]

        Collection<String> anyOfThem = countries;                  // a List, Set or Queue fits here
        // Collection<String> no = prices;                         <- compile error: a Map isn't a Collection
        System.out.println(anyOfThem.size() + " " + prices.keySet().size()); // 1 1
    }
}
