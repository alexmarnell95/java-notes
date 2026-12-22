package features.concurrency.examples;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;

/**
 * ConcurrentHashMap: thread-safe map with atomic compound operations.
 *
 * Each single call is safe, but two calls in a row are not: between your get and your put, another thread can
 * change the value. Do it in ONE call: merge, compute, computeIfAbsent, putIfAbsent.
 *
 * Alternatives: a plain HashMap can lose entries or get corrupted when threads share it.
 * Collections.synchronizedMap uses one lock for everything, so it's slower, and has the same get-then-put
 * problem. ConcurrentHashMap doesn't allow null keys or values.
 */
public final class ConcurrentHashMapExample {

    static int vote(BiConsumer<Map<String, Integer>, String> addVote) throws InterruptedException {
        ConcurrentMap<String, Integer> votes = new ConcurrentHashMap<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(4)) {
            for (int t = 0; t < 4; t++) {
                pool.submit(() -> {
                    for (int i = 0; i < 50_000; i++) {
                        addVote.accept(votes, "cats");
                    }
                });
            }
        }
        return votes.get("cats");
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("get then put: " + vote((votes, name) -> {
            Integer old = votes.get(name);
            votes.put(name, old == null ? 1 : old + 1);    // another thread may have voted in between
        }));                                               // usually far fewer than 200000
        System.out.println("merge:        " + vote((votes, name) -> votes.merge(name, 1, Integer::sum))); // merge:        200000

        ConcurrentMap<String, Integer> stock = new ConcurrentHashMap<>();
        stock.putIfAbsent("pears", 0);                     // atomic "add if missing"
        stock.compute("pears", (_, v) -> v + 5);           // atomic update
        ConcurrentMap<String, Set<String>> groups = new ConcurrentHashMap<>();
        groups.computeIfAbsent("fruit", _ -> ConcurrentHashMap.newKeySet()).add("kiwi"); // a thread-safe inner Set
        System.out.println(stock + " " + groups);          // {pears=5} {fruit=[kiwi]}
    }
}
