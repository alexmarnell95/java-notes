package features.varhandles.questions.answers;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * Q4: Release/acquire for a lock-free hand-off.
 *
 * The memory model's hand-off: plain writes, then a VOLATILE write of a flag; the reader does a
 * VOLATILE read, then plain reads. Here the flag is a plain field, written with setRelease and read
 * with getAcquire.
 *
 * Why it's still correct: setRelease stops the earlier plain writes (the message) from moving after it.
 * getAcquire stops the later plain reads from moving before it. So once the reader sees the new
 * sequence, it's guaranteed to see the message written before it. Exactly the guarantee a hand-off needs.
 *
 * What it gives up: volatile also forbids a volatile WRITE followed by a volatile READ of a DIFFERENT
 * variable from being reordered (the r1 == r2 == 0 test in memory model Q3). Release/acquire allows that.
 * A hand-off where only one side writes each variable never depends on it, so the cheaper mode is fine.
 *
 * Here the writer publishes 1,000,000 messages one at a time, each with two fields, and waits until the
 * reader has taken it. The reader checks that every message's two fields belong together.
 *
 * Remember:
 * - Publish: write the data (plain), THEN setRelease the sequence/flag.
 * - Consume: getAcquire the sequence/flag, THEN read the data (plain).
 * - That's the whole contract of an SPSC queue (algorithms/ringbuffer), the Disruptor and Aeron.
 */
public final class Q4 {

    static final int MESSAGES = 1_000_000;

    private long price;              // the message: plain fields
    private long quantity;
    private long published;          // sequence numbers: plain fields, accessed with release/acquire
    private long consumed;

    private static final VarHandle PUBLISHED;
    private static final VarHandle CONSUMED;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            PUBLISHED = lookup.findVarHandle(Q4.class, "published", long.class);
            CONSUMED = lookup.findVarHandle(Q4.class, "consumed", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Q4 channel = new Q4();
        long[] mismatches = new long[1];
        Thread reader = new Thread(() -> {
            for (long seq = 1; seq <= MESSAGES; seq++) {
                while ((long) PUBLISHED.getAcquire(channel) < seq) {     // 1. acquire the sequence...
                    Thread.onSpinWait();
                }
                if (channel.quantity != channel.price * 2) {             // 2. ...then read the message
                    mismatches[0]++;
                }
                CONSUMED.setRelease(channel, seq);                       // "you can overwrite it now"
            }
        });
        reader.start();

        long start = System.nanoTime();
        for (long seq = 1; seq <= MESSAGES; seq++) {
            while ((long) CONSUMED.getAcquire(channel) < seq - 1) {      // wait until the previous one was taken
                Thread.onSpinWait();
            }
            channel.price = seq;                                         // 1. write the message...
            channel.quantity = seq * 2;
            PUBLISHED.setRelease(channel, seq);                          // 2. ...then release the sequence
        }
        reader.join();
        System.out.printf("%,d messages handed over, mismatched messages: %d, %.0f ns per round trip%n",
                MESSAGES, mismatches[0], (System.nanoTime() - start) / (double) MESSAGES);
        // 1,000,000 messages handed over, mismatched messages: 0, ~120 ns per round trip
    }
}
