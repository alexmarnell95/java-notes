package algorithms.flyweightcodec.questions.answers;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Q1: A flyweight over a buffer.
 *
 * A FLYWEIGHT is a small object that holds only (buffer, offset). Its getters and setters read and write
 * the message's fields straight in the buffer, at offset + the field's fixed position:
 *     long orderId()          { return buffer.getLong(offset + 0); }
 *     void price(long value)  { buffer.putLong(offset + 8, value); }
 * wrap(buffer, offset) points it at another message: ONE flyweight object handles any number of
 * messages, so encoding and decoding allocate nothing, and there's no separate copy step: the bytes
 * written are ready to send, and the bytes received are read in place.
 *
 * Layout (24 bytes, little-endian):  orderId long @0 | price long @8 | quantity int @16 | side byte @20 | 3 padding
 * The padding keeps the next message's longs 8-byte aligned (offheap Q3).
 *
 * The catch: a flyweight is a VIEW, valid only while it's wrapped around that message. Keep a reference
 * to it, or to the buffer region, after the buffer is reused, and you're reading the next message
 * (the same aliasing risk as object reuse, garbagefree Q2). Copy out the values you need to keep.
 *
 * Remember:
 * - Flyweight = (buffer, offset) + getters/setters at fixed field offsets. wrap() to move it.
 * - One flyweight, any number of messages: no allocation and no copying.
 * - It's only a view: don't hold on to it, copy out what you need.
 */
public final class Q1 {

    static final class OrderFlyweight {
        static final int ORDER_ID = 0;
        static final int PRICE = 8;
        static final int QUANTITY = 16;
        static final int SIDE = 20;
        static final int LENGTH = 24;

        private ByteBuffer buffer;
        private int offset;

        OrderFlyweight wrap(ByteBuffer buffer, int offset) {
            this.buffer = buffer;
            this.offset = offset;
            return this;
        }

        long orderId() {
            return buffer.getLong(offset + ORDER_ID);
        }

        OrderFlyweight orderId(long value) {
            buffer.putLong(offset + ORDER_ID, value);
            return this;
        }

        long price() {
            return buffer.getLong(offset + PRICE);
        }

        OrderFlyweight price(long value) {
            buffer.putLong(offset + PRICE, value);
            return this;
        }

        int quantity() {
            return buffer.getInt(offset + QUANTITY);
        }

        OrderFlyweight quantity(int value) {
            buffer.putInt(offset + QUANTITY, value);
            return this;
        }

        char side() {
            return (char) buffer.get(offset + SIDE);
        }

        OrderFlyweight side(char value) {
            buffer.put(offset + SIDE, (byte) value);
            return this;
        }
    }

    public static void main(String[] args) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(1_024).order(ByteOrder.LITTLE_ENDIAN);
        OrderFlyweight order = new OrderFlyweight();                     // the only object

        for (int i = 0; i < 3; i++) {
            order.wrap(buffer, i * OrderFlyweight.LENGTH)
                    .orderId(100 + i).price(7_200 + i).quantity(10 * (i + 1)).side(i % 2 == 0 ? 'B' : 'S');
        }
        for (int i = 0; i < 3; i++) {
            order.wrap(buffer, i * OrderFlyweight.LENGTH);
            System.out.printf("order %d: %c %d @ %d%n", order.orderId(), order.side(), order.quantity(), order.price());
        }
        System.out.print("the raw bytes of the first order:");
        for (int i = 0; i < OrderFlyweight.LENGTH; i++) {
            System.out.printf(" %02x", buffer.get(i));
        }
        System.out.println();
        // order 100: B 10 @ 7200
        // order 101: S 20 @ 7201
        // order 102: B 30 @ 7202
        // the raw bytes of the first order: 64 00 00 00 00 00 00 00 20 1c 00 00 00 00 00 00 0a 00 00 00 42 00 00 00
        //                                   (100, little-endian)    (7200 = 0x1c20)        (10)        ('B')
    }
}
