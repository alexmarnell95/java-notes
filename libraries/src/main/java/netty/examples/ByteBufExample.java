package netty.examples;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.PooledByteBufAllocator;

/**
 * ByteBuf: write/read move the indexes, and pooled buffers must be released.
 */
public final class ByteBufExample {

    public static void main(String[] args) {
        ByteBuf buf = PooledByteBufAllocator.DEFAULT.buffer(32);
        try {
            buf.writeInt(7).writeLong(99L);                       // writerIndex: 0 -> 12
            System.out.println(buf.readInt() + " " + buf.readLong() + ", readable now " + buf.readableBytes());   // 7 99, readable now 0
        } finally {
            buf.release();                                        // back to the pool
        }
    }
}
