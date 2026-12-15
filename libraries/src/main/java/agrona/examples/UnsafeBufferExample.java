package agrona.examples;

import org.agrona.concurrent.UnsafeBuffer;
import support.JvmFlags;

/**
 * Read and write primitives at absolute offsets in a buffer.
 */
public final class UnsafeBufferExample {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, UnsafeBufferExample.class, args)) {
            return;
        }
        UnsafeBuffer buffer = new UnsafeBuffer(new byte[32]);    // or a ByteBuffer, or a memory address
        buffer.putLong(0, 123L);
        buffer.putInt(8, 7);
        buffer.putStringAscii(12, "GBP");                       // 4-byte length + 3 characters

        System.out.println(buffer.getLong(0) + " " + buffer.getInt(8) + " " + buffer.getStringAscii(12));   // 123 7 GBP
    }
}
