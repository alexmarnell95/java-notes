package features.falsesharing.questions.answers;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.concurrent.atomic.LongAdder;

/**
 * Q5: True sharing vs false sharing vs no sharing.
 *
 * Four threads, 20 million atomic increments each:
 * - TRUE SHARING: all four increment ONE AtomicLong. They really do need the same variable, so the line
 *   must move between cores on every increment. Padding can't help: there's nothing to separate.
 *   The fix is a different DESIGN: split the variable (LongAdder), or give each thread its own counter
 *   and add them up when reading.
 * - FALSE SHARING: each thread increments its own slot, but the slots are next to each other
 *   (AtomicLongArray slots 0-3). Almost as slow as true sharing.
 * - NO SHARING: the slots are 16 longs apart (128 bytes), starting at slot 16 to keep clear of the
 *   array header (Q4). Each core keeps its own line, so four threads take about as long as one.
 * - LongAdder: one counter for callers, but internally it gives contending threads separate,
 *   @Contended-padded cells (Q3), and sum() adds them up. Close to the no-sharing time.
 *
 * Remember:
 * - False sharing: fix with padding/spacing. True sharing: fix with a different design.
 * - A contended counter: LongAdder (fast writes, slower sum) instead of AtomicLong.
 * - The single-writer principle (varhandles Q6) avoids both: one writer per variable.
 */
public final class Q5 {

    static final int THREADS = 4;
    static final int ITERATIONS = 20_000_000;

    interface Increment {
        void apply(int threadIndex);
    }

    static long time(Increment increment) throws InterruptedException {
        Thread[] threads = new Thread[THREADS];
        long start = System.nanoTime();
        for (int t = 0; t < THREADS; t++) {
            int index = t;
            threads[t] = Thread.ofPlatform().start(() -> {
                for (int i = 0; i < ITERATIONS; i++) {
                    increment.apply(index);
                }
            });
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) throws InterruptedException {
        for (int round = 1; round <= 2; round++) {
            AtomicLong one = new AtomicLong();
            AtomicLongArray adjacent = new AtomicLongArray(THREADS);
            AtomicLongArray spread = new AtomicLongArray((THREADS + 1) * 16);
            LongAdder adder = new LongAdder();
            System.out.printf("round %d%n", round);
            System.out.printf("  true sharing (one AtomicLong):        %,6d ms%n", time(t -> one.incrementAndGet()));
            System.out.printf("  false sharing (adjacent slots):       %,6d ms%n", time(t -> adjacent.incrementAndGet(t)));
            System.out.printf("  no sharing (slots 128 bytes apart):   %,6d ms%n", time(t -> spread.incrementAndGet((t + 1) * 16)));
            System.out.printf("  LongAdder:                            %,6d ms   (sum %,d)%n", time(t -> adder.increment()), adder.sum());
        }
        // true sharing (one AtomicLong):        ~1,350 ms
        // false sharing (adjacent slots):       ~1,500-2,200 ms   (as bad as true sharing, or worse)
        // no sharing (slots 128 bytes apart):     ~130-180 ms     (the same as ONE thread doing 20 million)
        // LongAdder:                              ~180-220 ms
    }
}
