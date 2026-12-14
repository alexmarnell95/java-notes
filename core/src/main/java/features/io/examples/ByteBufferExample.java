package features.io.examples;

import java.nio.ByteBuffer;

/**
 * ByteBuffer: put data, flip() to switch to reading, get data, clear() to reuse.
 */
public final class ByteBufferExample {

    public static void main(String[] args) {
        ByteBuffer buffer = ByteBuffer.allocate(32);   // or allocateDirect(32) for off-heap
        buffer.putInt(7).putDouble(2.5).put((byte) 1);
        buffer.flip();                                 // limit = position, position = 0
        System.out.println(buffer.getInt() + " " + buffer.getDouble() + " " + buffer.get());
        System.out.println("remaining: " + buffer.remaining()); // 0
        buffer.clear();                                // ready to write again
        System.out.println("position " + buffer.position() + ", limit " + buffer.limit());
    }
}
