package chroniclemap.questions.answers;

import java.util.ArrayList;
import java.util.List;
import net.openhft.chronicle.map.ChronicleMap;
import support.JvmFlags;

/**
 * Q4: Atomic updates from many threads.
 *
 * get() then put() is two separate operations: two threads can both read 41 and both write 42, so one
 * increment is lost. That's the same race as count++ (see concurrency), just in a map.
 *
 * merge(), compute(), putIfAbsent(), replace(key, old, new) are ATOMIC in Chronicle Map: the whole
 * read-modify-write happens while holding the lock for that entry's SEGMENT. The map is split into
 * segments (like the old ConcurrentHashMap), each with its own lock, and those locks live in the shared
 * memory, so they work across PROCESSES too, not just threads.
 *
 * Remember:
 * - Read-modify-write = merge/compute (or a context lock), never get + put.
 * - The locks are per segment and inter-process: two services updating one persisted map are safe if
 *   they use atomic operations.
 * - Keep the work inside compute() short: it holds the segment lock while running.
 */
public final class Q4 {

    static long run(ChronicleMap<String, Long> counters, boolean atomic) throws InterruptedException {
        counters.clear();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            threads.add(Thread.ofPlatform().start(() -> {
                for (int i = 0; i < 100_000; i++) {
                    String key = "counter-" + (i % 4);
                    if (atomic) {
                        counters.merge(key, 1L, Long::sum);           // one atomic operation
                    } else {
                        Long current = counters.get(key);             // read...
                        counters.put(key, current == null ? 1 : current + 1);   // ...then write: a race
                    }
                }
            }));
        }
        for (Thread thread : threads) {
            thread.join();
        }
        long total = 0;
        for (long value : counters.values()) {
            total += value;
        }
        return total;
    }

    public static void main(String[] args) throws InterruptedException {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, Q4.class, args)) {
            return;
        }
        try (ChronicleMap<String, Long> counters = ChronicleMap.of(String.class, Long.class)
                .name("counters").entries(100).averageKey("counter-0").create()) {
            System.out.printf("get + put: total %,d (expected 400,000)%n", run(counters, false));
            System.out.printf("merge:     total %,d (expected 400,000)%n", run(counters, true));
            System.out.println("segments: " + counters.segments());
        }
        // get + put: total less than 400,000 (lost updates; the exact number varies)
        // merge:     total 400,000
    }
}
