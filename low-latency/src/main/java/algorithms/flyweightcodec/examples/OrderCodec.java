package algorithms.flyweightcodec.examples;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * A small flyweight codec (the finished version from the questions).
 *
 * Message = 8-byte header + fixed block (+ variable-length data):
 *   header:   templateId (short) | blockLength (short) | version (short) | varLength (short)
 *   NewOrder (template 1, version 2): orderId (long) | price (long) | quantity (int) | side (byte) | pad(3)
 *                                     | account (long, added in version 2)  then clientRef ASCII bytes
 *   Cancel   (template 2, version 1): orderId (long)
 * Little-endian. A flyweight never copies: getters read straight from the buffer at wrapOffset + field offset.
 */
public final class OrderCodec {

    public static final int HEADER_LENGTH = 8;

    private OrderCodec() {
    }

    /** Reads and writes the header at an offset. */
    public static final class Header {
        private ByteBuffer buffer;
        private int offset;

        public Header wrap(ByteBuffer buffer, int offset) {
            this.buffer = buffer;
            this.offset = offset;
            return this;
        }

        public int templateId() {
            return buffer.getShort(offset);
        }

        public int blockLength() {
            return buffer.getShort(offset + 2);
        }

        public int version() {
            return buffer.getShort(offset + 4);
        }

        public int varLength() {
            return buffer.getShort(offset + 6);
        }

        public Header set(int templateId, int blockLength, int version, int varLength) {
            buffer.putShort(offset, (short) templateId);
            buffer.putShort(offset + 2, (short) blockLength);
            buffer.putShort(offset + 4, (short) version);
            buffer.putShort(offset + 6, (short) varLength);
            return this;
        }

        /** Total bytes of this message, header included: how far to jump to the next one. */
        public int messageLength() {
            return HEADER_LENGTH + blockLength() + varLength();
        }
    }

    /** The NewOrder fixed block (and clientRef var data), version 2. */
    public static final class NewOrder {
        public static final int TEMPLATE_ID = 1;
        public static final int VERSION = 2;
        public static final int BLOCK_LENGTH = 40;            // version 1 had 32 (no account)
        public static final long NO_ACCOUNT = Long.MIN_VALUE;

        private static final int ORDER_ID = 0;
        private static final int PRICE = 8;
        private static final int QUANTITY = 16;
        private static final int SIDE = 20;
        private static final int ACCOUNT = 24 + 8;            // after 8 bytes of version-1 padding/reserved

        private ByteBuffer buffer;
        private int offset;                                   // start of the fixed block
        private int actingBlockLength;                        // the block length of the message being read
        private int actingVersion;
        private int varLength;

        /** For writing: wraps at the header, writes it, and positions on the block. */
        public NewOrder wrapForEncode(ByteBuffer buffer, int messageOffset, Header header, int clientRefLength) {
            header.wrap(buffer, messageOffset).set(TEMPLATE_ID, BLOCK_LENGTH, VERSION, clientRefLength);
            this.buffer = buffer;
            this.offset = messageOffset + HEADER_LENGTH;
            this.actingBlockLength = BLOCK_LENGTH;
            this.actingVersion = VERSION;
            this.varLength = clientRefLength;
            return this;
        }

        /** For reading: uses the header's block length and version, so older/newer messages work. */
        public NewOrder wrapForDecode(ByteBuffer buffer, int messageOffset, Header header) {
            this.buffer = buffer;
            this.offset = messageOffset + HEADER_LENGTH;
            this.actingBlockLength = header.blockLength();
            this.actingVersion = header.version();
            this.varLength = header.varLength();
            return this;
        }

        public long orderId() {
            return buffer.getLong(offset + ORDER_ID);
        }

        public NewOrder orderId(long value) {
            buffer.putLong(offset + ORDER_ID, value);
            return this;
        }

        public long price() {
            return buffer.getLong(offset + PRICE);
        }

        public NewOrder price(long value) {
            buffer.putLong(offset + PRICE, value);
            return this;
        }

        public int quantity() {
            return buffer.getInt(offset + QUANTITY);
        }

        public NewOrder quantity(int value) {
            buffer.putInt(offset + QUANTITY, value);
            return this;
        }

        public boolean isBuy() {
            return buffer.get(offset + SIDE) == 'B';
        }

        public NewOrder buy(boolean buy) {
            buffer.put(offset + SIDE, (byte) (buy ? 'B' : 'S'));
            return this;
        }

        /** Version 2 field: NO_ACCOUNT when reading a version 1 message. */
        public long account() {
            return actingVersion >= 2 ? buffer.getLong(offset + ACCOUNT) : NO_ACCOUNT;
        }

        public NewOrder account(long value) {
            buffer.putLong(offset + ACCOUNT, value);
            return this;
        }

        /** Copies the clientRef ASCII bytes into dst (reused by the caller); returns the length. */
        public int getClientRef(byte[] dst) {
            int start = offset + actingBlockLength;
            for (int i = 0; i < varLength; i++) {
                dst[i] = buffer.get(start + i);
            }
            return varLength;
        }

        /** Writes the clientRef as ASCII; must have the length given to wrapForEncode. */
        public NewOrder putClientRef(CharSequence text) {
            int start = offset + actingBlockLength;
            for (int i = 0; i < varLength; i++) {
                buffer.put(start + i, (byte) text.charAt(i));
            }
            return this;
        }
    }

    /** The Cancel fixed block, version 1. */
    public static final class Cancel {
        public static final int TEMPLATE_ID = 2;
        public static final int BLOCK_LENGTH = 8;

        private ByteBuffer buffer;
        private int offset;

        public Cancel wrapForEncode(ByteBuffer buffer, int messageOffset, Header header) {
            header.wrap(buffer, messageOffset).set(TEMPLATE_ID, BLOCK_LENGTH, 1, 0);
            this.buffer = buffer;
            this.offset = messageOffset + HEADER_LENGTH;
            return this;
        }

        public Cancel wrapForDecode(ByteBuffer buffer, int messageOffset) {
            this.buffer = buffer;
            this.offset = messageOffset + HEADER_LENGTH;
            return this;
        }

        public long orderId() {
            return buffer.getLong(offset);
        }

        public Cancel orderId(long value) {
            buffer.putLong(offset, value);
            return this;
        }
    }

    public static void main(String[] args) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(256).order(ByteOrder.LITTLE_ENDIAN);
        Header header = new Header();
        NewOrder order = new NewOrder();
        Cancel cancel = new Cancel();

        int offset = 0;
        order.wrapForEncode(buffer, offset, header, 4).orderId(1).price(7_215).quantity(100).buy(true).account(55).putClientRef("ab12");
        offset += header.messageLength();
        cancel.wrapForEncode(buffer, offset, header).orderId(1);
        int end = offset + header.messageLength();

        byte[] text = new byte[64];
        for (int at = 0; at < end; at += header.wrap(buffer, at).messageLength()) {
            header.wrap(buffer, at);
            if (header.templateId() == NewOrder.TEMPLATE_ID) {
                order.wrapForDecode(buffer, at, header);
                int length = order.getClientRef(text);
                System.out.println("NewOrder " + order.orderId() + " " + (order.isBuy() ? "BUY " : "SELL ") + order.quantity()
                        + " @ " + order.price() + " account " + order.account() + " ref " + new String(text, 0, length, java.nio.charset.StandardCharsets.US_ASCII));
            } else {
                System.out.println("Cancel " + cancel.wrapForDecode(buffer, at).orderId());
            }
        }
        // NewOrder 1 BUY 100 @ 7215 account 55 ref ab12
        // Cancel 1
    }
}
