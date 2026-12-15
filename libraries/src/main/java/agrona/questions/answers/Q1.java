package agrona.questions.answers;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.agrona.concurrent.UnsafeBuffer;
import support.JvmFlags;

/**
 * Q1: What Agrona is, and UnsafeBuffer.
 *
 * Agrona is a library of building blocks for low-latency Java, by Real Logic (Martin Thompson and
 * others). Aeron and SBE are built on it, and many trading systems use it directly: buffers, primitive
 * collections, lock-free queues and ring buffers, agents and idle strategies, clocks, counters.
 *
 * UnsafeBuffer (a DirectBuffer / MutableDirectBuffer / AtomicBuffer) gives fast, bounds-checked access
 * to raw memory: a byte[], a heap or direct ByteBuffer, or a native memory address. The same API works
 * for all of them.
 *   buffer.putLong(offset, value) / getLong(offset)   ABSOLUTE offsets, no position or limit
 *   putInt, putShort, putByte, putDouble, putStringAscii, putBytes...
 *
 * Differences from ByteBuffer:
 * - No position/limit/flip() state to get wrong. Every call says exactly where it reads or writes.
 * - One wrapper for heap, direct and native memory, and it can be re-pointed with wrap(...) (Q2).
 * - Ordered and volatile access (putLongVolatile, putLongOrdered, compareAndSetLong) for sharing memory
 *   between threads, or between processes through a memory-mapped file (Aeron, Chronicle).
 * - Native byte order by default (little-endian on x86 and ARM). ByteBuffer is big-endian by default.
 *
 * Remember:
 * - Agrona = the low-level toolkit under Aeron and SBE.
 * - UnsafeBuffer: absolute offsets, the same API for any memory, little-endian on most machines.
 * - You choose the offsets, so a wrong offset silently reads another field's bytes. That's why layouts
 *   are usually generated (SBE) or wrapped in flyweights (Q2).
 */
public final class Q1 {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q1.class, args)) {
            return;
        }

        UnsafeBuffer onHeap = new UnsafeBuffer(new byte[64]);
        onHeap.putInt(0, 42);
        onHeap.putLong(4, 1_234_567_890_123L);
        onHeap.putDouble(12, 99.5);
        int length = onHeap.putStringAscii(20, "EURUSD");          // 4-byte length + the characters
        System.out.println(onHeap.getInt(0) + " " + onHeap.getLong(4) + " " + onHeap.getDouble(12)
                + " " + onHeap.getStringAscii(20) + " (" + length + " bytes)");
        // 42 1234567890123 99.5 EURUSD (10 bytes)

        UnsafeBuffer offHeap = new UnsafeBuffer(ByteBuffer.allocateDirect(64));    // outside the Java heap
        offHeap.putLong(0, 7L);
        System.out.println("direct buffer? " + (offHeap.byteBuffer() != null && offHeap.byteBuffer().isDirect())
                + ", value " + offHeap.getLong(0));                                   // direct buffer? true, value 7

        System.out.println("native order: " + ByteOrder.nativeOrder());              // LITTLE_ENDIAN
        onHeap.putInt(40, 1);
        System.out.println("bytes of the int 1: " + onHeap.getByte(40) + " " + onHeap.getByte(41)
                + " " + onHeap.getByte(42) + " " + onHeap.getByte(43));               // 1 0 0 0 (little-endian)
        System.out.println("read as big-endian: " + onHeap.getInt(40, ByteOrder.BIG_ENDIAN));   // 16777216

        try {
            onHeap.getLong(60);                                     // needs bytes 60..67, but capacity is 64
        } catch (IndexOutOfBoundsException e) {
            System.out.println("bounds checked: " + e.getMessage());
        }
    }
}
