package algorithms.flyweightcodec.questions.answers;

import algorithms.flyweightcodec.examples.OrderCodec;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Q4: Versioning: adding a field without breaking old readers.
 *
 * Senders and receivers are upgraded at different times, so both directions must work:
 * - NEW reader, OLD message (version 1, block length 32, no account): the reader sees version 1 in the
 *   header and returns a "not present" value (NO_ACCOUNT) instead of reading past the block.
 * - OLD reader, NEW message (version 2, block length 40): the old reader knows only the first 32 bytes
 *   of fields, reads them at the same offsets, and uses the HEADER's block length (40, not its own 32)
 *   to find the variable data and the next message. It never sees the new field, and never breaks.
 * The rules that make this work (the same as SBE's, libraries/sbe Q4):
 * - Only ADD fields, at the END of the fixed block. Never move, resize or remove existing ones.
 * - Always take the block length and version from the MESSAGE'S header, not from your own code.
 * - New fields need a "missing" value for old messages.
 *
 * Here the version 1 encoder and decoder are simulated by hand-writing a version 1 header, and by a
 * "V1 reader" that only knows 32 bytes of fields.
 *
 * Remember:
 * - Add fields only at the end, and give them a null/missing value.
 * - Readers use the header's blockLength (to skip) and version (to know which fields exist).
 * - Then old and new code can talk to each other during a rolling upgrade.
 */
public final class Q4 {

    /** What a version-1 decoder knows: the first 32 bytes of NewOrder. */
    static final class NewOrderV1Reader {
        static final int V1_BLOCK_LENGTH = 32;
        private ByteBuffer buffer;
        private int offset;
        private int nextMessage;

        NewOrderV1Reader wrap(ByteBuffer buffer, int messageOffset, OrderCodec.Header header) {
            this.buffer = buffer;
            this.offset = messageOffset + OrderCodec.HEADER_LENGTH;
            this.nextMessage = messageOffset + header.messageLength();       // the HEADER's length, not 32
            return this;
        }

        long orderId() {
            return buffer.getLong(offset);
        }

        int quantity() {
            return buffer.getInt(offset + 16);
        }

        int nextMessage() {
            return nextMessage;
        }
    }

    public static void main(String[] args) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(512).order(ByteOrder.LITTLE_ENDIAN);
        OrderCodec.Header header = new OrderCodec.Header();
        OrderCodec.NewOrder v2 = new OrderCodec.NewOrder();

        // message 1: written by a version-1 sender (block length 32, no account field)
        header.wrap(buffer, 0).set(OrderCodec.NewOrder.TEMPLATE_ID, 32, 1, 0);
        buffer.putLong(8, 1).putLong(16, 7_200).putInt(24, 100).put(28, (byte) 'B');
        int second = 8 + 32;
        // message 2: written by a version-2 sender (block length 40, with account)
        v2.wrapForEncode(buffer, second, header, 0).orderId(2).price(7_300).quantity(200).buy(false).account(9_001);
        int end = second + header.messageLength();

        System.out.println("version 2 reader:");
        for (int at = 0; at < end; at += header.wrap(buffer, at).messageLength()) {
            v2.wrapForDecode(buffer, at, header.wrap(buffer, at));
            System.out.printf("  message v%d (block %d): id %d qty %d account %s%n", header.version(), header.blockLength(),
                    v2.orderId(), v2.quantity(), v2.account() == OrderCodec.NewOrder.NO_ACCOUNT ? "(not present)" : v2.account());
        }

        System.out.println("version 1 reader:");
        NewOrderV1Reader v1 = new NewOrderV1Reader();
        for (int at = 0; at < end; at = v1.nextMessage()) {
            v1.wrap(buffer, at, header.wrap(buffer, at));
            System.out.printf("  message v%d (block %d): id %d qty %d   (doesn't know about account)%n",
                    header.version(), header.blockLength(), v1.orderId(), v1.quantity());
        }
        // version 2 reader:
        //   message v1 (block 32): id 1 qty 100 account (not present)
        //   message v2 (block 40): id 2 qty 200 account 9001
        // version 1 reader:
        //   message v1 (block 32): id 1 qty 100   (doesn't know about account)
        //   message v2 (block 40): id 2 qty 200   (doesn't know about account)
    }
}
