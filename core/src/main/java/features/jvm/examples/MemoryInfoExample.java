package features.jvm.examples;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryUsage;

/**
 * The JVM's memory areas:
 *
 *   Heap           all objects. SHARED by every thread, and cleaned by the garbage collector
 *     young gen    new objects start here. Most die here too
 *     old gen      objects that survived several collections
 *   Thread stacks  one PER THREAD: a frame per method call, with its local variables and references
 *   Metaspace      class information. Shared
 *   Code cache     machine code made by the JIT. Shared
 *   Direct memory  off-heap buffers: ByteBuffer.allocateDirect. Shared
 *
 *   used = holding something now; committed = reserved from the OS so far; max = the most allowed (-1 = no limit)
 */
public final class MemoryInfoExample {

    static String mb(long bytes) {
        return bytes < 0 ? "no limit" : "%,d MB".formatted(bytes / (1024 * 1024));  // %,d adds the commas
    }

    static void show(String label, MemoryUsage usage) {
        System.out.println(label + ": used " + mb(usage.getUsed()) + ", committed " + mb(usage.getCommitted())
                + ", max " + mb(usage.getMax()));
    }

    public static void main(String[] args) {
        show("heap", ManagementFactory.getMemoryMXBean().getHeapMemoryUsage());
        show("non-heap", ManagementFactory.getMemoryMXBean().getNonHeapMemoryUsage());
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {   // each area separately
            show("  " + pool.getName(), pool.getUsage());
        }

        Runtime rt = Runtime.getRuntime();                       // the short way, for the heap only
        System.out.println("used heap: " + mb(rt.totalMemory() - rt.freeMemory()) + " of " + mb(rt.maxMemory()));
    }
}
