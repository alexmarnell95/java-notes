package algorithms.lockfreestack.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;

/**
 * Q4: Contention: counting failed CAS, and backing off.
 *
 * Every thread updates the same head. With more threads, more CAS attempts fail (someone else got
 * there first), and each failure is wasted work PLUS another trip for the cache line between cores.
 * Under heavy contention, threads spend most of their time failing.
 *
 * BACKOFF: after a failed CAS, wait a little (spin a few times with onSpinWait) before retrying, and
 * wait longer after repeated failures. Fewer threads hammer the line at the same moment, so more CASes
 * succeed. Here it raises throughput SIX times with 4 threads, and cuts failures from 60% to 2%. The best amount of backoff depends on the machine and the load:
 * measure it. (Other fixes: elimination (a push and a pop meeting can cancel out without touching head),
 * or avoid sharing in the first place: per-thread stacks.)
 *
 * Here: each thread does 1,000,000 push + pop pairs, without and with backoff.
 *
 * Remember:
 * - More threads on one CAS target = more failed CAS = wasted work and cache-line traffic.
 * - Backoff after a failed CAS reduces contention: often fewer failures and more throughput.
 * - The real fix for heavy contention is less sharing.
 */
public final class Q4 {

    static final class CountingStack {
        private static final class Node {
            final long value;
            final Node next;

            Node(long value, Node next) {
                this.value = value;
                this.next = next;
            }
        }

        private final AtomicReference<Node> head = new AtomicReference<>();
        final LongAdder failures = new LongAdder();
        private final boolean backoff;

        CountingStack(boolean backoff) {
            this.backoff = backoff;
        }

        void push(long value) {
            int attempt = 0;
            while (true) {
                Node current = head.get();
                if (head.compareAndSet(current, new Node(value, current))) {
                    return;
                }
                failures.increment();
                backOff(++attempt);
            }
        }

        long pop() {
            int attempt = 0;
            while (true) {
                Node current = head.get();
                if (current == null) {
                    return -1;
                }
                if (head.compareAndSet(current, current.next)) {
                    return current.value;
                }
                failures.increment();
                backOff(++attempt);
            }
        }

        private void backOff(int attempt) {
            if (backoff) {
                int spins = 1 << Math.min(attempt, 6);               // 2, 4, 8 ... up to 64 spins
                for (int i = 0; i < spins; i++) {
                    Thread.onSpinWait();
                }
            }
        }
    }

    static String run(int threads, boolean backoff) throws InterruptedException {
        CountingStack stack = new CountingStack(backoff);
        int operations = 1_000_000;
        List<Thread> workers = new ArrayList<>();
        long start = System.nanoTime();
        for (int t = 0; t < threads; t++) {
            workers.add(Thread.ofPlatform().start(() -> {
                for (int i = 0; i < operations; i++) {
                    stack.push(i);
                    stack.pop();
                }
            }));
        }
        for (Thread worker : workers) {
            worker.join();
        }
        double seconds = (System.nanoTime() - start) / 1e9;
        long total = 2L * operations * threads;
        return String.format("%5.1f M ops/s, %5.1f%% of CAS attempts failed", total / seconds / 1e6,
                100.0 * stack.failures.sum() / (total + stack.failures.sum()));
    }

    public static void main(String[] args) throws InterruptedException {
        run(4, false);                                                // warm up
        for (int threads : new int[] {1, 2, 4, 8}) {
            System.out.printf("%d thread(s): no backoff %s   |   backoff %s%n", threads, run(threads, false), run(threads, true));
        }
        // 1 thread(s): no backoff  90.0 M ops/s,  0.0% failed   |   backoff  89.4 M ops/s,  0.0% failed
        // 2 thread(s): no backoff  19.7 M ops/s, 27.8% failed   |   backoff  68.1 M ops/s,  1.1% failed
        // 4 thread(s): no backoff  13.0 M ops/s, 59.5% failed   |   backoff  79.4 M ops/s,  1.8% failed
        // 8 thread(s): no backoff  10.5 M ops/s, 63.1% failed   |   backoff  65.7 M ops/s,  3.7% failed
        // (backoff: 6 times the throughput with 4 threads)
    }
}
