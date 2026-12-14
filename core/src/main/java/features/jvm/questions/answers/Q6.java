package features.jvm.questions.answers;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.ref.WeakReference;

/**
 * Q6: How garbage collection works.
 *
 * REACHABILITY: an object stays alive while a chain of references leads to it from a GC ROOT. Roots
 * include local variables on thread stacks, static fields, and JNI references. Anything unreachable is
 * garbage, even objects that refer to each other in a cycle. There's no reference counting.
 *
 * GENERATIONAL HYPOTHESIS: most objects die young (temporary strings, iterators, request objects). So
 * the heap is split: new objects go into the YOUNG generation, which is collected often and cheaply.
 * The cost depends on the number of LIVE objects, and few survive. Objects that survive several
 * collections are promoted to the OLD generation, which is collected rarely.
 *
 * MINOR GC: collects only the young generation. Frequent and usually short.
 * MAJOR / FULL GC: collects the old generation (or everything). Rarer, and potentially much longer.
 * STOP-THE-WORLD: application threads are paused while (part of) the GC runs. Modern collectors do most
 * of their work CONCURRENTLY, alongside your threads, to keep these pauses short (Q7).
 *
 * Remember:
 * - "Unreachable" is what matters, not "unused". A forgotten reference in a static map keeps an object
 *   alive for ever (Q9).
 * - System.gc() is only a HINT. Never rely on it in real code.
 * - WeakReference: doesn't keep its object alive. SoftReference: cleared only under memory pressure.
 *   PhantomReference / Cleaner: for clean-up after collection (finalize() is deprecated).
 */
public final class Q6 {

    public static void main(String[] args) {
        Object data = new byte[1024];
        WeakReference<Object> weak = new WeakReference<>(data);
        System.gc();
        System.out.println("still strongly referenced, weak.get() != null: " + (weak.get() != null));

        data = null;                         // drop the only strong reference
        for (int i = 0; i < 5 && weak.get() != null; i++) {
            System.gc();                     // a hint; usually honoured in a small demo like this
        }
        System.out.println("unreachable, weak.get() == null:           " + (weak.get() == null));

        for (int i = 0; i < 200; i++) {
            byte[] garbage = new byte[100_000];  // short-lived: dies young
            garbage[0] = 1;
        }
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.printf("%-25s collections=%d total time=%d ms%n", gc.getName(), gc.getCollectionCount(), gc.getCollectionTime());
        }
    }
}
