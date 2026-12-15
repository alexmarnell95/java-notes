package netty.questions.answers;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.buffer.Unpooled;
import io.netty.util.IllegalReferenceCountException;
import java.nio.charset.StandardCharsets;

/**
 * Q3: ByteBuf: indexes, pooling and reference counting.
 *
 * ByteBuf has TWO indexes:  0 <= readerIndex <= writerIndex <= capacity
 *   write*() appends at writerIndex. read*() consumes from readerIndex. readableBytes() is the gap.
 *   get*(index) and set*(index) are absolute: they don't move the indexes.
 * No flip() as with ByteBuffer (which has one position for both, so you must flip between writing and
 * reading). Capacity grows automatically up to maxCapacity.
 *
 * HEAP buffers are backed by a byte[]. DIRECT buffers are off-heap: the OS can write them to a socket
 * without copying. POOLED buffers are reused from a pool (like a memory allocator), so busy servers
 * don't create a new buffer for every read. Netty's default allocator is pooled and direct.
 *
 * REFERENCE COUNTING: pooled and direct memory must go back to the pool. The GC can't know when, so each
 * ByteBuf has a reference count. It starts at 1, retain() adds 1, release() takes 1, and at 0 the memory
 * goes back to the pool. Using it afterwards throws IllegalReferenceCountException.
 * - FORGET to release: a memory LEAK, which grows until the server runs out of direct memory. Netty's
 *   ResourceLeakDetector samples buffers and logs "LEAK:" when one is garbage-collected unreleased.
 * - The rule: whoever handles a message LAST releases it. SimpleChannelInboundHandler releases for you
 *   after channelRead0. Passing a message on with ctx.fireChannelRead or writing it transfers
 *   responsibility to the next handler.
 *
 * Remember:
 * - readerIndex/writerIndex, no flip(). read/write move the indexes, get/set don't.
 * - Pooled direct buffers are fast, but must be released: refCnt 1 -> release() -> 0.
 * - The last handler to touch a message releases it (SimpleChannelInboundHandler does it for you).
 */
public final class Q3 {

    static void show(String label, ByteBuf buf) {
        System.out.printf("%-22s readerIndex=%d writerIndex=%d capacity=%d readable=%d%n",
                label, buf.readerIndex(), buf.writerIndex(), buf.capacity(), buf.readableBytes());
    }

    public static void main(String[] args) {
        ByteBuf buf = Unpooled.buffer(16);
        show("new", buf);
        buf.writeInt(42);
        buf.writeLong(1_234_567_890L);
        buf.writeCharSequence("hi", StandardCharsets.US_ASCII);
        show("after writing 14 bytes", buf);
        System.out.println("readInt: " + buf.readInt());
        show("after readInt", buf);
        System.out.println("getLong(4) (absolute, no index change): " + buf.getLong(4));
        show("after getLong", buf);
        buf.writeBytes(new byte[20]);                                     // grows automatically
        show("after writing 20 more", buf);

        ByteBufAllocator allocator = PooledByteBufAllocator.DEFAULT;
        ByteBuf pooled = allocator.directBuffer(64);
        System.out.println("pooled direct buffer: direct=" + pooled.isDirect() + ", refCnt=" + pooled.refCnt());   // true, 1
        pooled.retain();
        System.out.println("after retain: refCnt=" + pooled.refCnt());                                            // 2
        pooled.release();
        System.out.println("after release: refCnt=" + pooled.refCnt());                                           // 1
        boolean freed = pooled.release();
        System.out.println("after the last release: freed=" + freed + ", refCnt=" + pooled.refCnt());            // true, 0
        try {
            pooled.writeInt(1);
        } catch (IllegalReferenceCountException e) {
            System.out.println("using it now fails: " + e.getMessage());
        }
        try {
            pooled.release();
        } catch (IllegalReferenceCountException e) {
            System.out.println("releasing twice fails: " + e.getMessage());
        }
        buf.release();
    }
}
