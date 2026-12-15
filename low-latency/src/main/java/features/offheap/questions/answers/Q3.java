package features.offheap.questions.answers;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Q3: Atomic and ordered access off-heap.
 *
 * ByteBuffer.getLong/putLong are PLAIN accesses: no atomicity guarantees between threads, no ordering.
 * For lock-free structures in off-heap memory (counters, sequences, queues shared between threads or
 * processes) you need the VarHandle access modes (varhandles Q2) on the buffer's bytes:
 *   static final VarHandle LONGS = MethodHandles.byteBufferViewVarHandle(long[].class, ByteOrder.nativeOrder());
 *   LONGS.getAndAdd(buffer, byteOffset, 1L);        LONGS.compareAndSet(buffer, byteOffset, expected, next);
 *   LONGS.setRelease(buffer, byteOffset, value);     LONGS.getAcquire(buffer, byteOffset);
 * The second argument is a BYTE offset (not a long index).
 *
 * ALIGNMENT: atomic and ordered modes need the offset to be a multiple of the value's size (8 for longs),
 * relative to the real memory address. The CPU can only do atomic operations on aligned values (an
 * unaligned long could straddle two cache lines). Misaligned: IllegalStateException. allocateDirect
 * buffers are aligned to at least 8 bytes, so offsets 0, 8, 16... work. Plain get/set work at any offset.
 * (Use buffer.alignmentOffset(offset, 8) to check.)
 *
 * Remember:
 * - Off-heap atomics: MethodHandles.byteBufferViewVarHandle(long[].class, order), with BYTE offsets.
 * - Atomic/ordered modes need aligned offsets (multiples of 8 for longs) in a direct buffer.
 * - This is what Agrona's UnsafeBuffer.getAndAddLong / putLongOrdered / compareAndSetLong do.
 */
public final class Q3 {

    static final VarHandle LONGS = MethodHandles.byteBufferViewVarHandle(long[].class, ByteOrder.nativeOrder());

    public static void main(String[] args) throws InterruptedException {
        ByteBuffer shared = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder());
        int counterOffset = 0;
        int flagOffset = 8;

        Thread[] threads = new Thread[4];
        for (int t = 0; t < threads.length; t++) {
            threads[t] = Thread.ofPlatform().start(() -> {
                for (int i = 0; i < 250_000; i++) {
                    LONGS.getAndAdd(shared, counterOffset, 1L);              // atomic, off-heap
                }
            });
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.printf("4 threads x 250,000 getAndAdd: %,d%n", (long) LONGS.getVolatile(shared, counterOffset));

        boolean first = LONGS.compareAndSet(shared, flagOffset, 0L, 1L);
        boolean second = LONGS.compareAndSet(shared, flagOffset, 0L, 1L);
        System.out.println("compareAndSet 0 -> 1: first " + first + ", second " + second);

        LONGS.setRelease(shared, 16, 99L);
        System.out.println("getAcquire after setRelease: " + (long) LONGS.getAcquire(shared, 16));

        try {
            LONGS.getAndAdd(shared, 4, 1L);                                  // offset 4: not 8-byte aligned
        } catch (IllegalStateException e) {
            System.out.println("misaligned atomic access: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        System.out.println("plain getLong at offset 4 is fine: " + shared.getLong(4));
        // 4 threads x 250,000 getAndAdd: 1,000,000
        // compareAndSet 0 -> 1: first true, second false
        // getAcquire after setRelease: 99
        // misaligned atomic access: IllegalStateException: Misaligned access at index: 4
        // plain getLong at offset 4 is fine: 4294967296   (the top half of the counter and the bottom half of the flag)
    }
}
