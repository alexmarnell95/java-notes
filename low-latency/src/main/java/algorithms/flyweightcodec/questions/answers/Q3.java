package algorithms.flyweightcodec.questions.answers;

import algorithms.flyweightcodec.examples.OrderCodec;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import support.Jvm;

/**
 * Q3: Variable-length fields.
 *
 * Text such as a client reference has no fixed size. Encode it as a LENGTH followed by the bytes (here the
 * length lives in the header's varLength, and the ASCII bytes follow the fixed block).
 * - Writing: take any CharSequence (a reused StringBuilder, not a new String) and put each char as a byte.
 * - Reading: copy the bytes into a REUSED byte[] (or compare them in place) instead of new String(...).
 *   If you really need text, append into a reused StringBuilder.
 *
 * Why variable-length data goes at the END: every fixed field keeps a constant offset, so getters stay a
 * single read at a known position, in any order. If a variable field came first, every later field's
 * position would depend on its length, and you'd have to read things in order. SBE has the same rule:
 * fixed fields, then repeating groups, then variable-length data.
 *
 * The test writes and reads 1,000,000 messages, each with a different 8-character clientRef, using a
 * reused StringBuilder and byte[], and checks the bytes allocated.
 *
 * Remember:
 * - Var-length fields: length + bytes, AFTER all the fixed fields.
 * - Write from a reused CharSequence, read into a reused byte[]/StringBuilder: no Strings.
 * - Fixed fields first means every getter is O(1) at a constant offset.
 */
public final class Q3 {

    public static void main(String[] args) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(256).order(ByteOrder.LITTLE_ENDIAN);
        OrderCodec.Header header = new OrderCodec.Header();
        OrderCodec.NewOrder order = new OrderCodec.NewOrder();
        StringBuilder reference = new StringBuilder(16);          // reused for writing
        byte[] readBack = new byte[16];                           // reused for reading

        reference.append("ref-0042");
        order.wrapForEncode(buffer, 0, header, reference.length()).orderId(42).price(7_215).quantity(10).buy(true)
                .putClientRef(reference);
        System.out.println("message length: " + header.messageLength() + " bytes = 8 header + "
                + header.blockLength() + " fixed + " + header.varLength() + " clientRef");
        order.wrapForDecode(buffer, 0, header.wrap(buffer, 0));
        int length = order.getClientRef(readBack);
        System.out.println("clientRef read back: " + new String(readBack, 0, length, java.nio.charset.StandardCharsets.US_ASCII)
                + "   (a String only to print it)");

        long checksum = 0;
        for (int round = 0; round < 2; round++) {                 // round 0 warms up
            long before = Jvm.allocatedBytes();
            for (int i = 0; i < 1_000_000; i++) {
                reference.setLength(0);
                reference.append("ref-").append(i % 10_000);
                order.wrapForEncode(buffer, 0, header, reference.length()).orderId(i).price(7_200).quantity(1).buy(true)
                        .putClientRef(reference);
                order.wrapForDecode(buffer, 0, header.wrap(buffer, 0));
                checksum += order.getClientRef(readBack) + readBack[4];
            }
            if (round == 1) {
                System.out.println("1,000,000 encodes + decodes with a clientRef allocated " + (Jvm.allocatedBytes() - before)
                        + " bytes" + (checksum == 0 ? "!" : ""));
            }
        }
        // message length: 56 bytes = 8 header + 40 fixed + 8 clientRef
        // clientRef read back: ref-0042   (a String only to print it)
        // 1,000,000 encodes + decodes with a clientRef allocated 0 bytes
    }
}
