package features.falsesharing.questions.answers;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * Q4: False sharing in arrays: per-thread counters.
 *
 * A long[] is one block of memory: 8 slots per cache line. counts[0..3] for four threads are all in the
 * SAME line, so every increment by one thread invalidates the line for the other three: the same false
 * sharing as Q1, but harder to spot, because "each thread has its own slot" looks perfectly safe.
 *
 * Fix: space the slots out. Use slot (threadIndex + 1) * 16 (16 longs = 128 bytes apart), and leave the
 * slots in between unused. Same idea as padding fields.
 * Why + 1 (skip the first 16 slots)? The array's HEADER, including its LENGTH, is in the same cache line
 * as slot 0, and every thread reads the length for its bounds checks. Writing slot 0 would keep
 * invalidating the line that everyone else is reading. (The Disruptor pads the start and end of its ring
 * array for exactly this reason.)
 *
 * The increments use setVolatile, like the volatile fields in Q1. With plain counts[slot]++ the JIT may
 * keep the count in a register for the whole loop, and even plain or opaque stores mostly hide the cost:
 * the CPU queues them in its store buffer and writes several at once each time it gets the line. Code
 * that publishes data to other threads uses release or volatile writes, and does pay the full cost.
 *
 * Even better, often: keep the count in a LOCAL variable in each thread and write it to the shared array
 * once at the end. A local variable lives in a register, so it's never shared at all.
 *
 * Remember:
 * - Adjacent array slots written by different threads = false sharing.
 * - Space the slots out (index * 16 for longs), and keep away from the array's first line (its header).
 * - Best of all: accumulate locally, and publish once.
 */
public final class Q4 {

    static final int THREADS = 4;
    static final long ITERATIONS = 50_000_000L;
    static final VarHandle SLOT = MethodHandles.arrayElementVarHandle(long[].class);

    static long run(long[] counts, int stride, int firstSlot) throws InterruptedException {
        Thread[] threads = new Thread[THREADS];
        long start = System.nanoTime();
        for (int t = 0; t < THREADS; t++) {
            int slot = firstSlot + t * stride;
            threads[t] = Thread.ofPlatform().start(() -> {
                for (long i = 0; i < ITERATIONS; i++) {
                    SLOT.setVolatile(counts, slot, (long) SLOT.getVolatile(counts, slot) + 1);
                }
            });
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    static long runLocal(long[] counts) throws InterruptedException {
        Thread[] threads = new Thread[THREADS];
        long start = System.nanoTime();
        for (int t = 0; t < THREADS; t++) {
            int slot = t;
            threads[t] = Thread.ofPlatform().start(() -> {
                long local = 0;
                for (long i = 0; i < ITERATIONS; i++) {
                    local++;
                }
                counts[slot] = local;                    // one shared write at the end
            });
        }
        for (Thread thread : threads) {
            thread.join();
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) throws InterruptedException {
        for (int round = 1; round <= 3; round++) {
            long adjacent = run(new long[THREADS], 1, 0);
            long spread = run(new long[(THREADS + 1) * 16], 16, 16);
            long local = runLocal(new long[THREADS]);
            System.out.printf("round %d: adjacent slots %,5d ms   slots 128 bytes apart %,4d ms   local + one write %,3d ms%n",
                    round, adjacent, spread, local);
        }
        // round N: adjacent slots ~3,700-4,800 ms   slots 128 bytes apart ~240-340 ms   local + one write ~1-24 ms
        // (the local loop gets faster each round as the JIT compiles it: it ends up doing almost nothing)
    }
}
