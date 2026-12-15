package features.garbagefree.questions.answers;

import support.Jvm;

/**
 * Q2: Reusing objects instead of allocating.
 *
 * The simplest garbage-free technique: create objects ONCE, and reuse them for every message.
 * - A MUTABLE message object, refilled for each message (instead of a new immutable one each time).
 * - A StringBuilder (or byte buffer) that is reset with setLength(0) instead of created each time.
 * The Disruptor's pre-allocated ring of events, Agrona's buffers, SBE's flyweights and object pools
 * (algorithms/objectpool) are all versions of this idea.
 *
 * The risks:
 * - ALIASING: if anything keeps a reference to the reused object (puts it in a map, hands it to another
 *   thread, stores it as "the last order"), it will see the NEXT message's data. Copy the fields out if
 *   you need to keep them.
 * - THREAD SAFETY: a reused object must be used by one thread at a time (one per thread, or a pool).
 * - Bugs from stale fields: reset EVERY field for every message, or old values leak through.
 * - It's less readable than immutable objects. Do it on the hot path only, where measurement says so.
 *
 * Here the handler's "describe" output still goes to a StringBuilder. In a real system it'd go into a
 * byte buffer (Q4), because building a String at the end would allocate again.
 *
 * Remember:
 * - Pre-allocate, then reuse: mutable message objects, StringBuilder.setLength(0), buffers.
 * - Never keep a reference to a reused object: copy what you need.
 * - Reset every field for each use.
 */
public final class Q2 {

    record ImmutableOrder(long id, String side, long quantity, long price) {
    }

    /** Mutable and reused: one instance for every message. */
    static final class Order {
        long id;
        boolean buy;
        long quantity;
        long price;

        Order set(long id, boolean buy, long quantity, long price) {   // sets EVERY field
            this.id = id;
            this.buy = buy;
            this.quantity = quantity;
            this.price = price;
            return this;
        }
    }

    static long checksum;

    static void allocatingHandler(long id) {
        ImmutableOrder order = new ImmutableOrder(id, id % 2 == 0 ? "BUY" : "SELL", 100, 7_215);
        StringBuilder text = new StringBuilder();
        text.append(order.side()).append(' ').append(order.quantity()).append(" @ ").append(order.price());
        checksum += text.length() + order.id();
        keep = order;                                  // stored somewhere, so it escapes
    }

    static final Order REUSED_ORDER = new Order();
    static final StringBuilder REUSED_TEXT = new StringBuilder(64);

    static void reusingHandler(long id) {
        Order order = REUSED_ORDER.set(id, id % 2 == 0, 100, 7_215);
        StringBuilder text = REUSED_TEXT;
        text.setLength(0);                             // reset, keep the capacity
        text.append(order.buy ? "BUY" : "SELL").append(' ').append(order.quantity).append(" @ ").append(order.price);
        checksum += text.length() + order.id;
    }

    static Object keep;

    static long bytesPerMessage(java.util.function.LongConsumer handler) {
        for (long i = 0; i < 300_000; i++) {
            handler.accept(i);
        }
        long before = Jvm.allocatedBytes();
        for (long i = 0; i < 100_000; i++) {
            handler.accept(i);
        }
        return (Jvm.allocatedBytes() - before) / 100_000;
    }

    public static void main(String[] args) {
        System.out.println("new objects per message: " + bytesPerMessage(Q2::allocatingHandler) + " bytes per message");
        System.out.println("reused objects:          " + bytesPerMessage(Q2::reusingHandler) + " bytes per message");
        // new objects per message: 96 bytes per message
        // reused objects:          0 bytes per message
    }
}
