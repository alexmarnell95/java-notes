package features.memorymodel.questions.answers;

/**
 * Q2: Happens-before.
 *
 * The JAVA MEMORY MODEL (JMM, JLS chapter 17) defines which values a read may see when threads share
 * data. Its central idea: if action A HAPPENS-BEFORE action B, then B sees everything A (and anything
 * before A) wrote. Without a happens-before chain between a write and a read, the read may see an old
 * value, or the writes in a different order.
 *
 * The main rules (each creates a happens-before edge):
 * - PROGRAM ORDER: within one thread, each action happens-before the next.
 * - VOLATILE: a write to a volatile field happens-before every later read of that field.
 * - MONITOR: unlocking a lock happens-before every later lock of the same lock (synchronized, Lock).
 * - THREAD START: thread.start() happens-before everything the new thread does.
 * - THREAD JOIN: everything a thread does happens-before another thread returns from join() on it.
 * - TRANSITIVITY: A hb B and B hb C means A hb C.
 * - Also: final fields after construction (Q5), and java.util.concurrent's documented guarantees
 *   (putting into a ConcurrentHashMap or a BlockingQueue happens-before taking it out, and so on).
 *
 * PIGGYBACKING on volatile: the writer sets plain fields, THEN does a volatile write. The reader does a
 * volatile read, THEN reads the plain fields. Program order + the volatile rule + transitivity mean the
 * reader sees the plain fields too. The volatile write must come LAST, and the volatile read FIRST.
 * This is how every lock-free hand-off works (the ring buffer in algorithms, the Disruptor, Aeron).
 *
 * Remember:
 * - Happens-before = "is guaranteed to be visible to". No chain = no guarantee.
 * - volatile write (last) -> volatile read (first) publishes all the writes before it.
 * - start() and join() also create happens-before: data set before start() is safe to read in the thread.
 */
public final class Q2 {

    static int price;                 // plain
    static String symbol;             // plain
    static volatile boolean ready;    // the "publishing" flag

    public static void main(String[] args) throws InterruptedException {
        Thread reader = new Thread(() -> {
            while (!ready) {          // 1. volatile read FIRST...
                Thread.onSpinWait();
            }
            System.out.println("reader sees " + symbol + " @ " + price);   // 2. ...then the plain fields
        });
        reader.start();

        symbol = "VOD.L";             // 1. plain writes...
        price = 7_215;
        ready = true;                 // 2. ...then the volatile write LAST: publishes both
        reader.join();

        int[] result = new int[1];
        Thread worker = new Thread(() -> result[0] = 42);     // a plain write in another thread
        worker.start();
        worker.join();                                         // join() happens-after everything the worker did
        System.out.println("after join: " + result[0]);
        // reader sees VOD.L @ 7215
        // after join: 42
    }
}
