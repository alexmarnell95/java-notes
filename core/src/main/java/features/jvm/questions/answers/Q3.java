package features.jvm.questions.answers;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryUsage;

/**
 * Q3: Memory areas.
 *
 *   HEAP (shared)          all objects and arrays. Managed by the GC, and usually split into:
 *     young generation       where new objects are allocated (eden + survivor spaces). Collected often.
 *     old generation         objects that survived several young collections. Collected less often.
 *   STACK (one per thread) a frame per method call: local variables, operands and return address.
 *                          Freed automatically when the method returns. Not GC'd.
 *   METASPACE (shared)     class metadata: methods, fields, constant pools. Native memory, not heap.
 *   CODE CACHE (shared)    native code produced by the JIT.
 *   DIRECT memory          off-heap buffers (ByteBuffer.allocateDirect). Not moved by the GC.
 *
 * Remember:
 * - Objects live on the heap. Local primitives and REFERENCES live on the stack. (Escape analysis can
 *   sometimes avoid a heap allocation altogether: see low-latency/jit.)
 * - Only the heap, metaspace and code cache are shared between threads. Each thread's stack is private,
 *   which is why local variables are thread-safe.
 * - Memory used by the JVM process = heap + metaspace + thread stacks + code cache + direct memory +
 *   GC overhead. It's always more than -Xmx.
 */
public final class Q3 {

    static String kb(long bytes) {
        return bytes < 0 ? "n/a" : String.format("%,d KB", bytes / 1024);
    }

    public static void main(String[] args) {
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        MemoryUsage heap = memory.getHeapMemoryUsage();
        MemoryUsage nonHeap = memory.getNonHeapMemoryUsage();
        System.out.println("heap:     used " + kb(heap.getUsed()) + ", committed " + kb(heap.getCommitted()) + ", max " + kb(heap.getMax()));
        System.out.println("non-heap: used " + kb(nonHeap.getUsed()) + " (metaspace, code cache...)");

        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            System.out.printf("  %-35s %-8s used %s%n", pool.getName(), pool.getType(), kb(pool.getUsage().getUsed()));
        }
    }
}
