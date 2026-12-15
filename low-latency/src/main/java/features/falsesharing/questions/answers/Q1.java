package features.falsesharing.questions.answers;

/**
 * Q1: What false sharing is.
 *
 * CACHE COHERENCE: every core has its own L1/L2 caches, but they must agree on the value of each memory
 * location. The protocol (MESI and its variants) tracks each cache LINE: to WRITE to a line, a core
 * must own it exclusively, so every other core's copy is invalidated. Another core that then reads or
 * writes the line must fetch it back (from L3 or the other core's cache, ~40-100 ns).
 *
 * FALSE SHARING: two threads write DIFFERENT variables that happen to be in the SAME 64-byte line.
 * They share nothing logically, but the hardware moves the whole line between the cores on every write.
 * Each write becomes a cache miss. The line "ping-pongs" between the cores.
 *
 * Here two longs in one small object are certainly in the same line. Two Counter objects created far
 * apart (with a 1 KB array allocated between them) are on different lines.
 *
 * Remember:
 * - Caches work in 64-byte lines, and writing to a line takes it away from every other core.
 * - False sharing = threads writing different variables in the same line. Often 5-10 times slower.
 * - It's invisible in the code: it depends on memory layout. Suspect it when threads that "share
 *   nothing" scale badly.
 */
public final class Q1 {

    static final long ITERATIONS = 100_000_000L;

    static final class TwoCounters {         // a and b: 8 bytes apart, the same cache line
        volatile long a;
        volatile long b;
    }

    static final class Counter {
        volatile long value;
    }

    static long timeMillis(Runnable first, Runnable second) throws InterruptedException {
        Thread one = new Thread(first);
        Thread two = new Thread(second);
        long start = System.nanoTime();
        one.start();
        two.start();
        one.join();
        two.join();
        return (System.nanoTime() - start) / 1_000_000;
    }

    @SuppressWarnings("NonAtomicOperationOnVolatileField")
    public static void main(String[] args) throws InterruptedException {
        for (int round = 1; round <= 3; round++) {
            TwoCounters shared = new TwoCounters();
            long sameLine = timeMillis(
                    () -> { for (long i = 0; i < ITERATIONS; i++) { shared.a++; } },
                    () -> { for (long i = 0; i < ITERATIONS; i++) { shared.b++; } });

            Counter first = new Counter();
            byte[] gap = new byte[1_024];                  // pushes the second counter at least 1 KB away
            Counter second = new Counter();
            long apart = timeMillis(
                    () -> { for (long i = 0; i < ITERATIONS; i++) { first.value++; } },
                    () -> { for (long i = 0; i < ITERATIONS; i++) { second.value++; } });
            System.out.printf("round %d: same cache line %,5d ms   different lines %,5d ms   (gap %d)%n",
                    round, sameLine, apart, gap.length);
        }
        // round N: same cache line ~4,100 ms   different lines ~500-650 ms   (6-8 times slower)
        // (each thread does the same work either way: only the memory layout changed)
    }
}
