package features.concurrency.questions.answers;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Q4: ConcurrentHashMap.
 *
 * Each individual get() and put() on a ConcurrentHashMap is thread-safe, but put(w, get(w) + 1) is TWO
 * calls. Two threads can both get 5 and both put 6: that's a check-then-act race. merge, compute and
 * computeIfAbsent do the whole read-modify-write ATOMICALLY for that key.
 *
 * Why not the others:
 * - HashMap isn't thread-safe at all. Concurrent writes can lose entries or corrupt its internal structure.
 * - Collections.synchronizedMap locks the WHOLE map for every call, so it's slow under contention, and
 *   compound actions still need external locking.
 * - ConcurrentHashMap locks per bucket, its reads take no lock, and it has atomic compound operations built in.
 *
 * Remember:
 * - Use merge / compute / computeIfAbsent / putIfAbsent for updates. Never get-then-put.
 * - ConcurrentHashMap doesn't allow null keys or values.
 * - Its iterators never throw ConcurrentModificationException, but may or may not show concurrent updates.
 */
public final class Q4 {

    static Map<String, Integer> count(Map<String, Integer> map, boolean atomic) {
        List<String> words = List.of("a", "b", "a", "c", "a", "b");
        try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
            for (int t = 0; t < 8; t++) {
                pool.submit(() -> {
                    for (int i = 0; i < 10_000; i++) {
                        for (String w : words) {
                            if (atomic) {
                                map.merge(w, 1, Integer::sum);                 // atomic per key
                            } else {
                                map.put(w, map.getOrDefault(w, 0) + 1);        // race: get then put
                            }
                        }
                    }
                });
            }
        }
        return map;
    }

    public static void main(String[] args) {
        System.out.println("expected       {a=240000, b=160000, c=80000}");
        System.out.println("get-then-put:  " + count(new ConcurrentHashMap<>(), false)); // lower numbers
        System.out.println("merge:         " + count(new ConcurrentHashMap<>(), true));  // correct
    }
}
