package features.concurrency.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * ConcurrentHashMap: thread-safe map with atomic compound operations.
 */
public final class ConcurrentHashMapExample {

    public static void main(String[] args) {
        ConcurrentMap<String, Integer> counts = new ConcurrentHashMap<>();
        counts.merge("apples", 1, Integer::sum);           // atomic increment
        counts.merge("apples", 1, Integer::sum);
        counts.putIfAbsent("pears", 0);                    // atomic "add if missing"
        counts.compute("pears", (k, v) -> v + 5);          // atomic update

        ConcurrentMap<String, List<String>> groups = new ConcurrentHashMap<>();
        groups.computeIfAbsent("fruit", k -> new ArrayList<>()).add("kiwi"); // creates the list once
        // (the inner ArrayList itself isn't thread-safe: use a concurrent collection if threads share it)

        System.out.println(counts + " " + groups);
    }
}
