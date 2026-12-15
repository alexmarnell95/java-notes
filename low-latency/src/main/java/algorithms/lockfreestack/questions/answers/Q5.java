package algorithms.lockfreestack.questions.answers;

import algorithms.lockfreestack.examples.TreiberStack;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Q5: Putting it together: against locks and the JDK.
 *
 * Results here, 1 and 4 threads each doing push + pop pairs (millions of operations per second):
 *   threads   synchronized ArrayDeque   TreiberStack   TreiberStack + backoff (Q4)   ConcurrentLinkedDeque
 *   1                 ~57                    ~98                ~90                        ~37
 *   4                 ~24-30                 ~12                ~80                        ~10
 * - 1 thread: no contention, so the CAS always succeeds first time, and the Treiber stack is fastest.
 * - 4 threads: the plain Treiber stack COLLAPSES: most CAS attempts fail (Q4), and every failure drags
 *   the cache line around. The lock does better: a thread that holds it does its work without
 *   interference, and the others wait (spinning briefly, then parking). With backoff, the lock-free
 *   stack is best again.
 * The lessons: lock-free is not automatically faster; it's about PROGRESS guarantees (Q2). Under
 * contention, a single shared head is a bottleneck however it's protected, and naive CAS loops can be the
 * worst option. Measure, add backoff, and above all reduce sharing (per-thread structures, batching).
 *
 * Remember:
 * - Uncontended, CAS is cheap and lock-free wins. Contended, naive CAS loops can lose to a lock.
 * - Backoff after failed CAS makes a big difference under contention.
 * - Lock-free's real value is latency predictability (no paused lock holder), not raw throughput.
 */
public final class Q5 {

    interface IntStack {
        void push(Integer value);

        Integer pop();
    }

    static double run(IntStack stack, int threads) throws InterruptedException {
        int operations = 2_000_000;
        List<Thread> workers = new ArrayList<>();
        long start = System.nanoTime();
        for (int t = 0; t < threads; t++) {
            workers.add(Thread.ofPlatform().start(() -> {
                Integer value = 42;
                for (int i = 0; i < operations; i++) {
                    stack.push(value);
                    stack.pop();
                }
            }));
        }
        for (Thread worker : workers) {
            worker.join();
        }
        return 2.0 * operations * threads / ((System.nanoTime() - start) / 1e9) / 1e6;
    }

    public static void main(String[] args) throws InterruptedException {
        for (int round = 0; round < 2; round++) {                       // round 0 warms up
            for (int threads : new int[] {1, 4}) {
                ArrayDeque<Integer> deque = new ArrayDeque<>();
                IntStack locked = new IntStack() {
                    public synchronized void push(Integer value) {
                        deque.push(value);
                    }

                    public synchronized Integer pop() {
                        return deque.poll();
                    }
                };
                TreiberStack<Integer> treiber = new TreiberStack<>();
                IntStack lockFree = new IntStack() {
                    public void push(Integer value) {
                        treiber.push(value);
                    }

                    public Integer pop() {
                        return treiber.pop();
                    }
                };
                ConcurrentLinkedDeque<Integer> jdk = new ConcurrentLinkedDeque<>();
                IntStack concurrentDeque = new IntStack() {
                    public void push(Integer value) {
                        jdk.push(value);
                    }

                    public Integer pop() {
                        return jdk.poll();
                    }
                };
                double a = run(locked, threads);
                double b = run(lockFree, threads);
                double c = run(concurrentDeque, threads);
                Q4.CountingStack backoffStack = new Q4.CountingStack(true);
                double d = run(new IntStack() {
                    public void push(Integer value) {
                        backoffStack.push(value);
                    }

                    public Integer pop() {
                        long value = backoffStack.pop();
                        return value < 0 ? null : (int) value;
                    }
                }, threads);
                if (round == 1) {
                    System.out.printf("%d thread(s): synchronized ArrayDeque %5.1f   Treiber %5.1f   Treiber + backoff %5.1f   ConcurrentLinkedDeque %5.1f   (M ops/s)%n",
                            threads, a, b, d, c);
                }
            }
        }
        // 1 thread(s): synchronized ArrayDeque  56.9   Treiber  95.4   Treiber + backoff  91.2   ConcurrentLinkedDeque  37.7
        // 4 thread(s): synchronized ArrayDeque  23.9   Treiber  11.7   Treiber + backoff  79.8   ConcurrentLinkedDeque  10.7
    }
}
