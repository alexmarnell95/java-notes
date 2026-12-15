package agrona.questions.answers;

import java.nio.ByteBuffer;
import java.util.concurrent.ThreadLocalRandom;
import org.agrona.MutableDirectBuffer;
import org.agrona.collections.Long2LongHashMap;
import org.agrona.concurrent.Agent;
import org.agrona.concurrent.AgentRunner;
import org.agrona.concurrent.BackoffIdleStrategy;
import org.agrona.concurrent.MessageHandler;
import org.agrona.concurrent.UnsafeBuffer;
import org.agrona.concurrent.ringbuffer.ManyToOneRingBuffer;
import org.agrona.concurrent.ringbuffer.RingBufferDescriptor;
import support.JvmFlags;

/**
 * Q7: Putting it together: an order-processing agent.
 *
 *   producer 1 --\
 *                 >-- ManyToOneRingBuffer (bytes) --> PositionAgent (one thread, AgentRunner)
 *   producer 2 --/                                     - decodes in place (flyweight, Q2)
 *                                                      - account -> net position in a Long2LongHashMap (Q3)
 *
 * Everything on the hot path is allocation-free: producers encode into a reused buffer, the ring
 * buffer copies bytes, and the agent decodes in place and updates a primitive map. Only ONE thread
 * ever touches the map, so it needs no locks at all. This is the SINGLE-WRITER PRINCIPLE, the core of
 * this style of design (LMAX, Aeron): give each piece of state one owner thread, and send it messages.
 *
 * Remember:
 * - Producers -> ring buffer -> one agent that owns the state: no locks, no shared mutable data.
 * - Encode and decode with flyweights over buffers, and keep state in primitive collections.
 * - To check the result, the producers also keep their own expected totals.
 * - A primitive map's missingValue can never be stored. Choose one that real data can't take (Long.MIN_VALUE
 *   here, since a position can be 0).
 * - An exception in doWork() goes to the AgentRunner's error handler, and the loop carries on. Log it
 *   and count it, or it can go unnoticed.
 */
public final class Q7 {

    static final int ORDER = 1;
    static final int ACCOUNT = 0;       // long
    static final int QUANTITY = 8;      // int, + for buy, - for sell
    static final int LENGTH = 12;

    static final class PositionAgent implements Agent, MessageHandler {
        private final ManyToOneRingBuffer ring;
        // NOT 0 as the missing value: a net position of 0 is real data, and Agrona maps refuse to store
        // their missing value (IllegalArgumentException: cannot accept missingValue)
        static final long MISSING = Long.MIN_VALUE;
        final Long2LongHashMap positions = new Long2LongHashMap(MISSING);
        volatile long ordersProcessed;

        PositionAgent(ManyToOneRingBuffer ring) {
            this.ring = ring;
        }

        @Override
        public int doWork() {
            return ring.read(this, 100);                    // up to 100 messages per duty cycle
        }

        @Override
        public void onMessage(int typeId, MutableDirectBuffer buffer, int index, int length) {
            long account = buffer.getLong(index + ACCOUNT);
            int quantity = buffer.getInt(index + QUANTITY);
            long current = positions.get(account);
            positions.put(account, (current == MISSING ? 0 : current) + quantity);
            ordersProcessed++;                               // only this thread writes it
        }

        @Override
        public String roleName() {
            return "positions";
        }
    }

    static void encode(MutableDirectBuffer buffer, long account, int quantity) {
        buffer.putLong(ACCOUNT, account);
        buffer.putInt(QUANTITY, quantity);
    }

    public static void main(String[] args) throws InterruptedException {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q7.class, args)) {
            return;
        }

        int capacity = (1 << 16) + RingBufferDescriptor.TRAILER_LENGTH;      // 64 KB + trailer
        ManyToOneRingBuffer ring = new ManyToOneRingBuffer(new UnsafeBuffer(ByteBuffer.allocateDirect(capacity)));
        PositionAgent agent = new PositionAgent(ring);
        AgentRunner runner = new AgentRunner(new BackoffIdleStrategy(), Throwable::printStackTrace, null, agent);
        AgentRunner.startOnThread(runner);

        int perProducer = 200_000;
        long[][] expected = new long[2][5];                 // [producer][account 0..4]
        Thread[] producers = new Thread[2];
        for (int p = 0; p < 2; p++) {
            int id = p;
            producers[p] = Thread.ofPlatform().start(() -> {
                UnsafeBuffer message = new UnsafeBuffer(new byte[LENGTH]);
                ThreadLocalRandom random = ThreadLocalRandom.current();
                for (int i = 0; i < perProducer; i++) {
                    int account = random.nextInt(5);
                    int quantity = (random.nextBoolean() ? 1 : -1) * (1 + random.nextInt(100));
                    encode(message, account, quantity);
                    expected[id][account] += quantity;
                    while (!ring.write(ORDER, message, 0, LENGTH)) {
                        Thread.onSpinWait();
                    }
                }
            });
        }
        for (Thread producer : producers) {
            producer.join();
        }
        while (agent.ordersProcessed < 2L * perProducer) {
            Thread.onSpinWait();                            // wait for the agent to catch up
        }
        runner.close();

        boolean allCorrect = true;
        for (long account = 0; account < 5; account++) {
            long want = expected[0][(int) account] + expected[1][(int) account];
            long got = agent.positions.get(account);
            allCorrect &= want == got;
            System.out.printf("account %d: position %,8d%n", account, got);
        }
        System.out.printf("orders processed %,d, all positions correct? %b%n", agent.ordersProcessed, allCorrect);
        // the positions are random; orders processed 400,000, all positions correct? true
    }
}
