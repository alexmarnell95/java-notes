package features.offheap.questions.answers;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import support.Jvm;

/**
 * Q1: Heap vs direct buffers.
 *
 * ByteBuffer.allocate(n)         a HEAP buffer: wraps a normal byte[] on the Java heap.
 * ByteBuffer.allocateDirect(n)   a DIRECT buffer: n bytes of NATIVE memory (malloc'd outside the heap).
 *                                Only the small ByteBuffer object itself is on the heap.
 *
 * Why direct ("off-heap") memory:
 * - The GC never scans, copies or compacts its contents: a 10 GB direct buffer costs the GC nothing (Q5).
 * - I/O: the OS can read/write it directly. A heap buffer passed to a socket or file channel is first
 *   COPIED into a temporary direct buffer by the JDK.
 * - It can be shared between processes when it's a memory-mapped file (Q4).
 * Costs: allocating it is slow (malloc + zeroing), so allocate once and reuse; there are no objects, only
 * bytes at offsets (Q2); and mistakes are memory bugs, not exceptions (with Unsafe-style access).
 *
 * Freeing: there is no free(). The native memory is released when the ByteBuffer OBJECT is garbage
 * collected (a Cleaner runs). If the heap is quiet, that can take a long time, so direct memory can run
 * out while the heap looks fine.
 * The limit: -XX:MaxDirectMemorySize (by default, the same as -Xmx). Going over it throws
 * "OutOfMemoryError: Direct buffer memory", shown below in a child JVM with a 64 MB limit.
 *
 * Remember:
 * - allocate = heap (byte[]); allocateDirect = native memory, invisible to the GC.
 * - Allocate direct buffers once at start-up and reuse them; they're freed only when GC'd.
 * - -XX:MaxDirectMemorySize limits direct memory: "OutOfMemoryError: Direct buffer memory".
 */
public final class Q1 {

    public static void main(String[] args) {
        if (args.length > 0) {                                     // child: keep allocating 16 MB buffers
            List<ByteBuffer> kept = new ArrayList<>();
            try {
                while (true) {
                    kept.add(ByteBuffer.allocateDirect(16 * 1024 * 1024));
                }
            } catch (OutOfMemoryError e) {
                System.out.println("after " + kept.size() * 16 + " MB of direct buffers: " + e);
            }
            return;
        }
        ByteBuffer heap = ByteBuffer.allocate(1_024);
        ByteBuffer direct = ByteBuffer.allocateDirect(1_024);
        System.out.println("heap buffer:   isDirect=" + heap.isDirect() + ", hasArray=" + heap.hasArray());
        System.out.println("direct buffer: isDirect=" + direct.isDirect() + ", hasArray=" + direct.hasArray());

        long start = System.nanoTime();
        for (int i = 0; i < 10_000; i++) {
            ByteBuffer.allocate(4_096);
        }
        long heapNanos = (System.nanoTime() - start) / 10_000;
        start = System.nanoTime();
        for (int i = 0; i < 10_000; i++) {
            ByteBuffer.allocateDirect(4_096);
        }
        long directNanos = (System.nanoTime() - start) / 10_000;
        System.out.printf("allocating 4 KB: heap ~%,d ns, direct ~%,d ns%n", heapNanos, directNanos);

        Jvm.runAndCapture(Q1.class, List.of("-XX:MaxDirectMemorySize=64m"), "child").forEach(System.out::println);
        // heap buffer:   isDirect=false, hasArray=true
        // direct buffer: isDirect=true, hasArray=false
        // allocating 4 KB: heap ~1,400 ns, direct ~2,300 ns    (not yet warmed up, but direct is slower: allocate once)
        // after 64 MB of direct buffers: java.lang.OutOfMemoryError: Cannot reserve 16777216 bytes of direct buffer
        //     memory (allocated: 67108864, limit: 67108864)
    }
}
