package features.memorymodel.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Q4: Atomicity: volatile is not enough for count++.
 *
 * count++ is THREE steps: read count, add 1, write count. volatile makes each read and write visible,
 * but doesn't make the three steps one indivisible operation. Two threads can both read 41 and both
 * write 42, and one increment is lost. (VISIBILITY and ATOMICITY are different problems.)
 *
 * Fixes:
 * - AtomicInteger.incrementAndGet(): a single atomic read-modify-write (a CPU instruction such as
 *   lock xadd, or a compare-and-set loop). The usual choice for counters (or LongAdder, when many
 *   threads write and reads are rare).
 * - synchronized (or a Lock) around count++: only one thread at a time.
 *
 * long and double: the JLS allows a write to a NON-volatile 64-bit field to be done as two separate
 * 32-bit writes ("word tearing"), so a reader could see half of each value. volatile longs and doubles
 * are always atomic. On today's 64-bit JVMs, plain long/double writes are atomic in practice too, but
 * only volatile is guaranteed.
 *
 * Remember:
 * - volatile = visibility and ordering, NOT atomicity of compound actions (++, +=, check-then-act).
 * - Atomic* classes or locks for read-modify-write.
 * - Shared long/double that may be written and read concurrently: make them volatile (or use AtomicLong).
 */
public final class Q4 {

    static volatile int volatileCount;
    static final AtomicInteger atomicCount = new AtomicInteger();
    static int lockedCount;
    static final Object LOCK = new Object();

    static void runThreads(Runnable increment) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            threads.add(Thread.ofPlatform().start(() -> {
                for (int i = 0; i < 100_000; i++) {
                    increment.run();
                }
            }));
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }

    @SuppressWarnings("NonAtomicOperationOnVolatileField")
    public static void main(String[] args) throws InterruptedException {
        runThreads(() -> volatileCount++);
        runThreads(atomicCount::incrementAndGet);
        runThreads(() -> {
            synchronized (LOCK) {
                lockedCount++;
            }
        });
        System.out.printf("volatile int ++:  %,d (expected 400,000)%n", volatileCount);
        System.out.printf("AtomicInteger:    %,d%n", atomicCount.get());
        System.out.printf("synchronized ++:  %,d%n", lockedCount);
        // volatile int ++:  less than 400,000 (lost updates: the number varies)
        // AtomicInteger:    400,000
        // synchronized ++:  400,000
    }
}
