package algorithms.lockfreestack.questions.answers;

import algorithms.lockfreestack.examples.TreiberStack;
import java.util.ArrayDeque;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.LongAdder;

/**
 * Q2: Lock-free, wait-free and blocking.
 *
 * PROGRESS GUARANTEES, from weakest to strongest:
 * - BLOCKING: a thread can stop others from making progress. If the thread holding a lock is paused
 *   (descheduled by the OS, a page fault, stuck in a GC safepoint, a debugger breakpoint, or simply slow),
 *   EVERY other thread that needs the lock waits, however long that takes.
 * - LOCK-FREE: at any moment, SOME thread makes progress. A thread's CAS can fail only because another
 *   thread's CAS succeeded. One paused thread never stops the others. (An individual thread can in theory
 *   keep failing forever: possible starvation.)
 * - WAIT-FREE: EVERY thread finishes each operation in a bounded number of its own steps, whatever the
 *   others do. The strongest and hardest (e.g. a getAndAdd counter, or the SPSC ring buffer's offer/poll).
 * The Treiber stack is LOCK-FREE.
 *
 * The demo: one thread enters the synchronized stack's lock and "gets paused" (sleeps 200 ms inside it).
 * Three other threads then try to push: with the lock, they all wait 200 ms; with the lock-free stack,
 * a paused thread holds nothing, so the others carry on.
 *
 * Remember:
 * - Blocking: a paused lock holder stops everyone. Lock-free: some thread always progresses.
 *   Wait-free: every thread progresses.
 * - Lock-free = immune to a slow or paused thread, which is what matters most for latency.
 * - Lock-free is not automatically FASTER (Q5): it's about progress, not throughput.
 */
public final class Q2 {

    static final ArrayDeque<Integer> LOCKED = new ArrayDeque<>();

    static long othersMillis(Runnable pausedThread, Runnable othersWork) throws InterruptedException {
        Thread paused = new Thread(pausedThread);
        paused.start();
        Thread.sleep(20);                                       // let it get "stuck" first
        CountDownLatch done = new CountDownLatch(3);
        LongAdder total = new LongAdder();
        long start = System.nanoTime();
        for (int t = 0; t < 3; t++) {
            Thread.ofPlatform().start(() -> {
                long s = System.nanoTime();
                othersWork.run();
                total.add(System.nanoTime() - s);
                done.countDown();
            });
        }
        done.await();
        long wall = (System.nanoTime() - start) / 1_000_000;
        paused.join();
        return wall;
    }

    public static void main(String[] args) throws InterruptedException {
        long locked = othersMillis(() -> {
            synchronized (LOCKED) {
                LOCKED.push(1);
                sleep(200);                                     // paused while holding the lock
            }
        }, () -> {
            for (int i = 0; i < 1_000; i++) {
                synchronized (LOCKED) {
                    LOCKED.push(i);
                }
            }
        });
        TreiberStack<Integer> lockFree = new TreiberStack<>();
        long free = othersMillis(() -> {
            lockFree.push(1);
            sleep(200);                                         // paused between operations: holds nothing
        }, () -> {
            for (int i = 0; i < 1_000; i++) {
                lockFree.push(i);
            }
        });
        System.out.println("synchronized stack: the other 3 threads took " + locked + " ms (waiting for the paused one)");
        System.out.println("lock-free stack:    the other 3 threads took " + free + " ms");
        // synchronized stack: the other 3 threads took 168 ms (waiting for the paused one)
        // lock-free stack:    the other 3 threads took 2 ms
    }

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
