package algorithms.flyweightcodec.questions.answers;

import algorithms.flyweightcodec.examples.OrderCodec;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import support.Jvm;

/**
 * Q5: Putting it together: against objects and text.
 *
 * A million orders, encoded into a buffer and decoded again, two ways:
 * - TEXT + OBJECTS: build a CSV line ("42,7215,100,B,ref-42") with a StringBuilder, convert to bytes; decode
 *   with new String, split(","), parse each field, and create an Order record. Typical of JSON/CSV/FIX
 *   handling with ordinary Java code.
 * - FLYWEIGHT: put the fields straight into the buffer at fixed offsets; read them straight back.
 *
 * Results here: the flyweight is ~13 times faster (27 ns vs 348 ns per message) and allocates nothing
 * (vs 551 bytes per message). Its messages are actually BIGGER here (56 bytes vs ~20-30): fixed-size
 * fields always take 8 bytes for a long, even for small numbers, plus padding and a header. Speed comes
 * from fixed offsets and no parsing, not from size. (Where size matters, SBE can use smaller types such
 * as int32 or uint8, and some codecs add varint or compression.)
 *
 * When to use what: text formats are readable, flexible and universal (APIs, configs, logs). Binary
 * flyweight codecs are for hot paths: market data, order entry, inter-process messaging, persisted
 * journals. In production, generate them from a schema with SBE (libraries/sbe) rather than by hand.
 *
 * Remember:
 * - Text + objects: allocation and parsing for every message. Flyweights: neither.
 * - Fixed offsets make every field access a single memory read.
 * - Use SBE (or similar) to generate flyweight codecs from a schema.
 */
public final class Q5 {

    record Order(long id, long price, int quantity, boolean buy, String clientRef) {
    }

    static final int COUNT = 1_000_000;

    static long textRoundTrips(ByteBuffer buffer) {
        long checksum = 0;
        StringBuilder line = new StringBuilder(64);
        for (int i = 0; i < COUNT; i++) {
            line.setLength(0);
            line.append(i).append(',').append(7_200 + i % 50).append(',').append(100).append(',').append(i % 2 == 0 ? 'B' : 'S')
                    .append(",ref-").append(i % 10_000);
            byte[] bytes = line.toString().getBytes(StandardCharsets.US_ASCII);
            buffer.put(0, bytes);
            byte[] received = new byte[bytes.length];
            buffer.get(0, received);
            String[] fields = new String(received, StandardCharsets.US_ASCII).split(",");
            Order order = new Order(Long.parseLong(fields[0]), Long.parseLong(fields[1]), Integer.parseInt(fields[2]),
                    fields[3].equals("B"), fields[4]);
            checksum += order.price() * order.quantity() + order.clientRef().length();
        }
        return checksum;
    }

    static long flyweightRoundTrips(ByteBuffer buffer) {
        long checksum = 0;
        OrderCodec.Header header = new OrderCodec.Header();
        OrderCodec.NewOrder order = new OrderCodec.NewOrder();
        StringBuilder reference = new StringBuilder(16);
        byte[] readBack = new byte[16];
        for (int i = 0; i < COUNT; i++) {
            reference.setLength(0);
            reference.append("ref-").append(i % 10_000);
            order.wrapForEncode(buffer, 0, header, reference.length()).orderId(i).price(7_200 + i % 50).quantity(100)
                    .buy(i % 2 == 0).putClientRef(reference);
            order.wrapForDecode(buffer, 0, header.wrap(buffer, 0));
            checksum += order.price() * order.quantity() + order.getClientRef(readBack);
        }
        return checksum;
    }

    public static void main(String[] args) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(256).order(ByteOrder.LITTLE_ENDIAN);
        for (int round = 0; round < 3; round++) {                      // rounds 0-1 warm up
            long before = Jvm.allocatedBytes();
            long start = System.nanoTime();
            long a = textRoundTrips(buffer);
            long textNanos = System.nanoTime() - start;
            long textBytes = Jvm.allocatedBytes() - before;

            before = Jvm.allocatedBytes();
            start = System.nanoTime();
            long b = flyweightRoundTrips(buffer);
            long flyNanos = System.nanoTime() - start;
            long flyBytes = Jvm.allocatedBytes() - before;
            if (round == 2) {
                System.out.printf("text + objects: %5.0f ns per message, %6.1f bytes allocated per message (checksum %d)%n",
                        textNanos / (double) COUNT, textBytes / (double) COUNT, a);
                System.out.printf("flyweight:      %5.0f ns per message, %6.1f bytes allocated per message (checksum %d)%n",
                        flyNanos / (double) COUNT, flyBytes / (double) COUNT, b);
            }
        }
        System.out.println("encoded size: CSV like \"42,7215,100,B,ref-42\" ~20-30 bytes; flyweight 8 + 40 + 8 = 56 bytes");
        // encoded size: CSV like "42,7215,100,B,ref-42" ~20-30 bytes; flyweight 8 + 40 + 8 = 56 bytes
        // text + objects:   348 ns per message,  551.1 bytes allocated per message (checksum 722457889000)
        // flyweight:         27 ns per message,    0.0 bytes allocated per message (checksum 722457889000)
    }
}
