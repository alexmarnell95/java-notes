package algorithms.objectpool.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Q3: Pools and threads.
 *
 * Q1's pool shares `free` and `size` with no synchronisation: two threads acquiring at once can get the
 * SAME object (both read size = 5, both take free[4]), or corrupt the array. That's the double-owner bug
 * from Q2, caused by a race.
 *
 * Thread-safe designs:
 * 1. ONE POOL PER THREAD (ThreadLocal<Pool>): no sharing, no synchronisation, fastest. But an object must
 *    be RELEASED BY THE THREAD THAT ACQUIRED IT. If thread A acquires and thread B releases, B's pool
 *    grows and A's drains: the objects migrate.
 * 2. A SYNCHRONIZED pool: simple and correct for any threads, but every acquire/release takes the lock.
 * 3. A LOCK-FREE pool: free objects on a Treiber stack (lockfreestack). Any thread can acquire and
 *    release. But a pool REUSES nodes or objects, which is exactly the ABA situation (lockfreestack Q3)
 *    if the free list links the pooled objects themselves. This version allocates a fresh node per
 *    release, which is ABA-safe but allocates. Safe and allocation-free needs a stamped reference, or
 *    the design in Q5.
 * Cross-thread release (the common case: one thread creates messages, another finishes with them) rules
 * out plain thread-local pools. Q5 shows the usual low-latency answer: hand objects back to their owner
 * through a queue.
 *
 * The demo: 4 threads hammer each design, and count how often two threads held the same object at once.
 *
 * Remember:
 * - A plain pool shared between threads hands the same object to two threads.
 * - ThreadLocal pools: fastest, but release on the acquiring thread only.
 * - Shared pools need a lock or a lock-free structure, and lock-free pools must think about ABA.
 */
public final class Q3 {

    interface Pool {
        Token acquire();

        void release(Token token);
    }

    /** A pooled object that notices if two threads hold it at once. */
    static final class Token {
        private final java.util.concurrent.atomic.AtomicInteger holders = new java.util.concurrent.atomic.AtomicInteger();

        boolean take() {
            return holders.incrementAndGet() == 1;
        }

        void give() {
            holders.decrementAndGet();
        }
    }

    static Pool unsafe(int size) {
        Q1.Pool<Token> pool = new Q1.Pool<>(size, Token::new);
        return new Pool() {
            public Token acquire() {
                return pool.acquire();
            }

            public void release(Token token) {
                pool.release(token);
            }
        };
    }

    static Pool synchronizedPool(int size) {
        Q1.Pool<Token> pool = new Q1.Pool<>(size, Token::new);
        return new Pool() {
            public synchronized Token acquire() {
                return pool.acquire();
            }

            public synchronized void release(Token token) {
                pool.release(token);
            }
        };
    }

    static Pool threadLocal(int size) {
        ThreadLocal<Q1.Pool<Token>> pools = ThreadLocal.withInitial(() -> new Q1.Pool<>(size, Token::new));
        return new Pool() {
            public Token acquire() {
                return pools.get().acquire();
            }

            public void release(Token token) {
                pools.get().release(token);
            }
        };
    }

    static Pool lockFree(int size) {
        record Node(Token token, Node next) {
        }
        AtomicReference<Node> head = new AtomicReference<>();
        for (int i = 0; i < size; i++) {
            head.set(new Node(new Token(), head.get()));
        }
        Supplier<Token> grow = Token::new;
        return new Pool() {
            public Token acquire() {
                while (true) {
                    Node current = head.get();
                    if (current == null) {
                        return grow.get();
                    }
                    if (head.compareAndSet(current, current.next())) {
                        return current.token();
                    }
                }
            }

            public void release(Token token) {
                while (true) {
                    Node current = head.get();
                    if (head.compareAndSet(current, new Node(token, current))) {      // a new node: no ABA
                        return;
                    }
                }
            }
        };
    }

    static String hammer(Pool pool) throws InterruptedException {
        java.util.concurrent.atomic.LongAdder sharedTwice = new java.util.concurrent.atomic.LongAdder();
        java.util.concurrent.atomic.LongAdder crashes = new java.util.concurrent.atomic.LongAdder();
        List<Thread> threads = new ArrayList<>();
        long start = System.nanoTime();
        for (int t = 0; t < 4; t++) {
            threads.add(Thread.ofPlatform().start(() -> {
                for (int i = 0; i < 1_000_000; i++) {
                    try {
                        Token token = pool.acquire();
                        if (!token.take()) {
                            sharedTwice.increment();
                        }
                        token.give();
                        pool.release(token);
                    } catch (RuntimeException e) {             // the unsafe pool can hand out null, or overflow
                        crashes.increment();
                    }
                }
            }));
        }
        for (Thread thread : threads) {
            thread.join();
        }
        long millis = (System.nanoTime() - start) / 1_000_000;
        return String.format("held by two threads at once %,7d times, exceptions %,9d, %,4d ms", sharedTwice.sum(), crashes.sum(), millis);
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("unsafe shared pool: " + hammer(unsafe(64)));
        System.out.println("synchronized pool:  " + hammer(synchronizedPool(64)));
        System.out.println("ThreadLocal pools:  " + hammer(threadLocal(64)));
        System.out.println("lock-free pool:     " + hammer(lockFree(64)));
        // unsafe shared pool: held by two threads at once 1,620,576 times, exceptions   776,577,  272 ms   (nulls, a corrupted array)
        // synchronized pool:  held by two threads at once       0 times, exceptions         0,  353-483 ms
        // ThreadLocal pools:  held by two threads at once       0 times, exceptions         0,   54 ms   (nothing shared)
        // lock-free pool:     held by two threads at once       0 times, exceptions         0,  677 ms   (contended CAS,
        //                                                                                               and a node per release)
    }
}
