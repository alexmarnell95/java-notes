package sbe.questions.answers;

import java.lang.management.ManagementFactory;
import org.agrona.concurrent.UnsafeBuffer;
import sbe.generated.MessageHeaderDecoder;
import sbe.generated.MessageHeaderEncoder;
import sbe.generated.NewOrderDecoder;
import sbe.generated.NewOrderEncoder;
import sbe.generated.Side;
import support.JvmFlags;
import tools.jackson.databind.json.JsonMapper;

/**
 * Q5: Putting it together: SBE vs JSON.
 *
 * Each round encodes an order and decodes it again, then sums a field (so the JIT can't remove the
 * work). SBE reuses one buffer and one encoder/decoder pair. Jackson writes a byte[] and reads it back
 * into a new record.
 *
 * Typical results: SBE takes tens of nanoseconds per round and allocates NOTHING. JSON takes hundreds
 * of nanoseconds to microseconds, and allocates hundreds to thousands of bytes per message (the
 * byte[], the record, the Strings, parser state). At a million messages a second, that's gigabytes of
 * garbage a second, and GC pauses (JMH Q5).
 * (For real numbers use JMH. This simple loop is enough to show the size of the gap.)
 *
 * JSON is still the better choice when: humans read it, the other side is a browser or a third
 * party, the schema changes often and informally, or the volume is low. SBE is for high-volume,
 * latency-sensitive links where both ends share the schema. Middle ground: Protobuf and similar formats
 * are compact and evolvable, but they allocate when decoding.
 *
 * Remember:
 * - SBE: tens of ns and zero garbage per message. JSON: ~10x to 100x slower, and allocates.
 * - Choose by who reads it and how much of it there is. Not every message needs to be binary.
 */
public final class Q5 {

    record Order(long orderId, String symbol, String side, int quantity, long price, long account) {
    }

    static long allocatedBytes() {
        return ((com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean()).getCurrentThreadAllocatedBytes();
    }

    /** Reused SBE objects. In a nested class, so they're only created when first used: after main() has
     *  restarted the JVM with the Agrona flag (a static field of Q5 itself would be created before that). */
    static final class Sbe {
        static final UnsafeBuffer BUFFER = new UnsafeBuffer(new byte[128]);
        static final MessageHeaderEncoder HEADER_ENCODER = new MessageHeaderEncoder();
        static final MessageHeaderDecoder HEADER_DECODER = new MessageHeaderDecoder();
        static final NewOrderEncoder ENCODER = new NewOrderEncoder();
        static final NewOrderDecoder DECODER = new NewOrderDecoder();
    }

    static final JsonMapper MAPPER = JsonMapper.builder().build();

    static long sbeRound(long i) {
        Sbe.ENCODER.wrapAndApplyHeader(Sbe.BUFFER, 0, Sbe.HEADER_ENCODER)
                .orderId(i).symbol("VOD.L").side(Side.BUY).quantity((int) (i & 1023)).price(7_215).account(42);
        Sbe.DECODER.wrapAndApplyHeader(Sbe.BUFFER, 0, Sbe.HEADER_DECODER);
        return Sbe.DECODER.quantity() + Sbe.DECODER.orderId();
    }

    static long jsonRound(long i) {
        byte[] json = MAPPER.writeValueAsBytes(new Order(i, "VOD.L", "BUY", (int) (i & 1023), 7_215, 42));
        Order order = MAPPER.readValue(json, Order.class);
        return order.quantity() + order.orderId();
    }

    interface Round {
        long run(long i);
    }

    static void measure(String name, Round round, int n) {
        long sink = 0;
        for (int i = 0; i < 200_000; i++) {
            sink += round.run(i);                              // warm-up
        }
        long allocatedBefore = allocatedBytes();
        long start = System.nanoTime();
        for (int i = 0; i < n; i++) {
            sink += round.run(i);
        }
        long nanos = System.nanoTime() - start;
        long allocated = allocatedBytes() - allocatedBefore;
        System.out.printf("%-5s %,8.1f ns per message, %,7.1f bytes allocated per message (sink %d)%n",
                name, (double) nanos / n, (double) allocated / n, sink % 10);
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q5.class, args)) {
            return;
        }
        int n = 1_000_000;
        measure("SBE", Q5::sbeRound, n);
        measure("JSON", Q5::jsonRound, n);
        // SBE   ~ 19 ns per message,       0 bytes allocated per message
        // JSON  ~ 1,500 ns per message, ~ 2,000 bytes allocated per message (about 80x slower)
    }
}
