package features.jvm.examples;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;

/**
 * Read heap usage from inside the program: Runtime and the MemoryMXBean.
 */
public final class MemoryInfoExample {

    public static void main(String[] args) {
        Runtime rt = Runtime.getRuntime();
        long mb = 1024 * 1024;
        System.out.println("max heap (-Xmx):  " + rt.maxMemory() / mb + " MB");
        System.out.println("committed heap:   " + rt.totalMemory() / mb + " MB");
        System.out.println("used heap:        " + (rt.totalMemory() - rt.freeMemory()) / mb + " MB");
        System.out.println("CPUs:             " + rt.availableProcessors());

        MemoryUsage nonHeap = ManagementFactory.getMemoryMXBean().getNonHeapMemoryUsage();
        System.out.println("non-heap used:    " + nonHeap.getUsed() / mb + " MB");
    }
}
