package features.garbagefree.examples;

import support.Jvm;

/**
 * Measure how many bytes a piece of code allocates: read the thread's allocation counter before and after.
 */
public final class MeasureAllocationExample {

    public static void main(String[] args) {
        long before = Jvm.allocatedBytes();
        long[] array = new long[1_000];                          // 8,016 bytes (16-byte header + 8,000)
        long allocated = Jvm.allocatedBytes() - before;
        System.out.println("allocated " + allocated + " bytes for an array of " + array.length);   // allocated 8016 bytes
    }
}
