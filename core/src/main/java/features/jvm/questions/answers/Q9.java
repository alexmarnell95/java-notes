package features.jvm.questions.answers;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;

/**
 * Q9: Memory leaks.
 *
 * The GC frees UNREACHABLE objects. A leak in Java is an object that's still REACHABLE, but that the
 * program will never use again. The GC can't know that, so the object stays for ever.
 *
 * Common causes:
 * 1. Static or long-lived collections that only grow (caches with no eviction, "registries").
 * 2. Listeners and callbacks that are registered but never removed.
 * 3. ThreadLocals on pooled threads that are never removed (the thread lives for ever, and so does the value).
 * 4. Inner classes or lambdas that capture `this`, keeping a large outer object alive.
 * 5. Unclosed resources (streams, connections) and their native buffers.
 * 6. Keys whose hashCode changes while they're in a HashMap: they become unreachable through the map,
 *    but are still stored in it (equalshashcode Q5).
 *
 * Finding it: watch heap-after-GC climbing in the GC log (Q8). Take a heap dump (jcmd <pid> GC.heap_dump
 * file.hprof, or automatically with -XX:+HeapDumpOnOutOfMemoryError), open it in Eclipse MAT or
 * VisualVM, and look at the "dominator tree" and the path to the GC roots of the biggest objects.
 *
 * Remember:
 * - Leak = unintentionally reachable. Look at what's HOLDING the objects, not at the objects themselves.
 * - Bound every cache: a max size plus eviction (LinkedHashMap removeEldestEntry, Caffeine).
 * - Always remove() ThreadLocals in a finally block when using thread pools.
 */
public final class Q9 {

    private static final List<byte[]> REQUEST_HISTORY = new ArrayList<>(); // grows for ever: the leak

    static void handleRequest() {
        byte[] requestData = new byte[100_000];
        REQUEST_HISTORY.add(requestData);   // "for debugging"... never cleared
    }

    static long usedHeapAfterGcMb() {
        System.gc();
        return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed() / (1024 * 1024);
    }

    public static void main(String[] args) {
        for (int round = 1; round <= 5; round++) {
            for (int i = 0; i < 200; i++) {
                handleRequest();
            }
            System.out.println("after " + round * 200 + " requests: used heap after GC ~" + usedHeapAfterGcMb() + " MB");
        }
        REQUEST_HISTORY.clear();             // the fix: don't hold on (or bound the collection)
        System.out.println("after clearing:      used heap after GC ~" + usedHeapAfterGcMb() + " MB");
    }
}
