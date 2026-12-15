package agrona.questions.answers;

import org.agrona.DirectBuffer;
import org.agrona.MutableDirectBuffer;
import org.agrona.concurrent.UnsafeBuffer;
import support.JvmFlags;

/**
 * Q2: Encoding a message into a buffer (the flyweight pattern).
 *
 * Layout (fixed size, 36 bytes, little-endian):
 *   offset 0   long   orderId
 *   offset 8   byte   side (0 = BUY, 1 = SELL)
 *   offset 9   (3 bytes padding, so the int that follows is aligned)
 *   offset 12  int    quantity
 *   offset 16  long   price, in hundredths (no double for money: OOP Q2)
 *   offset 24  12 bytes symbol, ASCII, padded with spaces
 *
 * A FLYWEIGHT is a small, reusable object that holds no data itself. It WRAPS a buffer at an offset,
 * and its getters and setters read and write the bytes in place. One encoder and one decoder object can
 * handle millions of messages: wrap, read/write, wrap the next. No new Order per message, so no garbage
 * and no GC pauses, and no copying. The bytes in the buffer are already the message that goes on the
 * network or to disk.
 *
 * This is exactly the code that SBE generates from an XML schema (see sbe). Writing it by hand shows
 * how it works, but generated code avoids offset mistakes.
 *
 * Remember:
 * - Flyweight = wrap(buffer, offset), then getters/setters at fixed offsets. Reuse it for every message.
 * - Fixed-size fields first, at aligned offsets. Variable-length data at the end.
 * - Fixed-point longs for prices.
 */
public final class Q2 {

    static final int ORDER_ID = 0;
    static final int SIDE = 8;
    static final int QUANTITY = 12;
    static final int PRICE = 16;
    static final int SYMBOL = 24;
    static final int SYMBOL_LENGTH = 12;
    static final int LENGTH = SYMBOL + SYMBOL_LENGTH;           // 36

    static final class OrderEncoder {
        private MutableDirectBuffer buffer;
        private int offset;

        OrderEncoder wrap(MutableDirectBuffer buffer, int offset) {
            this.buffer = buffer;
            this.offset = offset;
            return this;
        }

        OrderEncoder orderId(long value) {
            buffer.putLong(offset + ORDER_ID, value);
            return this;
        }

        OrderEncoder side(boolean buy) {
            buffer.putByte(offset + SIDE, (byte) (buy ? 0 : 1));
            return this;
        }

        OrderEncoder quantity(int value) {
            buffer.putInt(offset + QUANTITY, value);
            return this;
        }

        OrderEncoder price(long hundredths) {
            buffer.putLong(offset + PRICE, hundredths);
            return this;
        }

        OrderEncoder symbol(String symbol) {
            for (int i = 0; i < SYMBOL_LENGTH; i++) {
                buffer.putByte(offset + SYMBOL + i, (byte) (i < symbol.length() ? symbol.charAt(i) : ' '));
            }
            return this;
        }
    }

    static final class OrderDecoder {
        private DirectBuffer buffer;
        private int offset;

        OrderDecoder wrap(DirectBuffer buffer, int offset) {
            this.buffer = buffer;
            this.offset = offset;
            return this;
        }

        long orderId() {
            return buffer.getLong(offset + ORDER_ID);
        }

        boolean isBuy() {
            return buffer.getByte(offset + SIDE) == 0;
        }

        int quantity() {
            return buffer.getInt(offset + QUANTITY);
        }

        long price() {
            return buffer.getLong(offset + PRICE);
        }

        String symbol() {                                    // allocates a String: fine for printing, avoid on the hot path
            return buffer.getStringWithoutLengthAscii(offset + SYMBOL, SYMBOL_LENGTH).trim();
        }

        @Override
        public String toString() {
            return "Order{id=" + orderId() + ", " + (isBuy() ? "BUY" : "SELL") + " " + quantity() + " "
                    + symbol() + " @ " + price() / 100 + "." + String.format("%02d", price() % 100) + "}";
        }
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q2.class, args)) {
            return;
        }

        UnsafeBuffer buffer = new UnsafeBuffer(new byte[LENGTH * 3]);
        OrderEncoder encoder = new OrderEncoder();               // ONE encoder for all messages
        encoder.wrap(buffer, 0).orderId(1).side(true).quantity(100).price(10_525).symbol("VOD.L");
        encoder.wrap(buffer, LENGTH).orderId(2).side(false).quantity(250).price(9_910).symbol("BARC.L");
        encoder.wrap(buffer, LENGTH * 2).orderId(3).side(true).quantity(10).price(1_250_000).symbol("AZN.L");

        OrderDecoder decoder = new OrderDecoder();               // ONE decoder for all messages
        for (int i = 0; i < 3; i++) {
            System.out.println(decoder.wrap(buffer, i * LENGTH));
        }
        // Order{id=1, BUY 100 VOD.L @ 105.25}
        // Order{id=2, SELL 250 BARC.L @ 99.10}
        // Order{id=3, BUY 10 AZN.L @ 12500.00}

        System.out.println("quantity of message 2, read directly: " + buffer.getInt(LENGTH + QUANTITY));   // 250
    }
}
