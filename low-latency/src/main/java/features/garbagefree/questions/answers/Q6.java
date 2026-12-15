package features.garbagefree.questions.answers;

import java.nio.charset.StandardCharsets;
import support.Jvm;

/**
 * Q6: Putting it together: a garbage-free message handler.
 *
 * Messages arrive as ASCII bytes, one per line: "BUY,17,250,10125" (side, instrument id, quantity, price).
 * The handler:
 * - PARSES fields straight from the byte[] with offsets (Q4): no String.split, no substring, no Integer.
 * - REUSES one mutable Order (Q2).
 * - Keeps net positions in a pre-sized long[] indexed by instrument id (Q3): no Map<Integer, Long>.
 * - Accumulates notional in a primitive long.
 * Everything is allocated once in the constructor. Handling a message allocates nothing.
 *
 * Compare: a "normal" version would do new String(bytes).split(",") (a String, an array, four Strings,
 * plus the regex machinery), Integer.parseInt on each, and a HashMap<Integer, Long> merge (boxing):
 * hundreds of bytes per message. At a million messages a second, that's hundreds of MB/s of garbage.
 *
 * Remember:
 * - Parse in place with offsets, reuse objects, use primitive arrays and fields.
 * - Allocate everything up front (constructor / start-up), and nothing per message.
 * - Verify with allocatedBytes (or -prof gc) in a test.
 */
public final class Q6 {

    static final class Order {
        boolean buy;
        int instrument;
        long quantity;
        long price;
    }

    static final class Handler {
        private final Order order = new Order();             // reused for every message
        private final long[] positions = new long[1_024];    // net position per instrument id
        private long notional;
        private int index;                                   // parse position

        void onMessage(byte[] bytes, int offset, int length) {
            index = offset;
            int end = offset + length;
            order.buy = bytes[index] == 'B';
            skipField(bytes, end);
            order.instrument = (int) nextNumber(bytes, end);
            order.quantity = nextNumber(bytes, end);
            order.price = nextNumber(bytes, end);

            positions[order.instrument] += order.buy ? order.quantity : -order.quantity;
            notional += order.quantity * order.price;
        }

        private void skipField(byte[] bytes, int end) {
            while (index < end && bytes[index] != ',') {
                index++;
            }
            index++;                                         // past the comma
        }

        private long nextNumber(byte[] bytes, int end) {
            long value = 0;
            while (index < end && bytes[index] != ',') {
                value = value * 10 + (bytes[index] - '0');
                index++;
            }
            index++;
            return value;
        }

        long position(int instrument) {
            return positions[instrument];
        }

        long notional() {
            return notional;
        }
    }

    /** Feeds every line of the input to the handler. */
    static void replay(Handler handler, byte[] input) {
        int start = 0;
        for (int i = 0; i < input.length; i++) {
            if (input[i] == '\n') {
                handler.onMessage(input, start, i - start);
                start = i + 1;
            }
        }
    }

    public static void main(String[] args) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            text.append(i % 3 == 0 ? "SELL" : "BUY").append(',').append(i % 50).append(',')
                    .append(100 + i % 7 * 50).append(',').append(10_000 + i % 300).append('\n');
        }
        byte[] input = text.toString().getBytes(StandardCharsets.US_ASCII);      // set-up: allocating is fine here

        Handler handler = new Handler();
        for (int round = 0; round < 50; round++) {
            replay(handler, input);                                               // warm up
        }
        long before = Jvm.allocatedBytes();
        int rounds = 100;
        for (int round = 0; round < rounds; round++) {
            replay(handler, input);
        }
        long allocated = Jvm.allocatedBytes() - before;
        System.out.printf("handled %,d messages, allocated %,d bytes (%.3f bytes per message)%n",
                rounds * 10_000, allocated, allocated / (rounds * 10_000.0));
        System.out.println("position in instrument 17: " + handler.position(17) + ", notional so far: " + handler.notional());
        // handled 1,000,000 messages, allocated 0 bytes (0.000 bytes per message)
        // position in instrument 17: 2580000, notional so far: 3805224780000
    }
}
