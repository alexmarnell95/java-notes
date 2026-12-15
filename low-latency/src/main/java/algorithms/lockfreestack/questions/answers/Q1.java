package algorithms.lockfreestack.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;

/**
 * Q1: A Treiber stack: push and pop with compare-and-set.
 *
 * The whole stack is a linked list of immutable nodes, and the ONLY shared mutable state is the head
 * reference. Every operation follows the same COMPARE-AND-SET LOOP:
 *   1. read the current head
 *   2. prepare the new state privately (a new node pointing at the head; or the head's next node)
 *   3. compareAndSet(head, expected = what we read, new = what we prepared)
 *   4. if it failed, another thread changed head in between: go back to 1
 * The CAS succeeds only if head is still exactly what we read, so no update is ever lost, and there's
 * no lock. Nodes are immutable after construction, and the CAS (volatile semantics) publishes them
 * safely (memory model Q5).
 *
 * The test: 4 threads each push 1,000,000 numbers and pop 1,000,000 times, concurrently. Every value
 * pushed must be popped exactly once: the totals of pushed and popped values must match.
 *
 * Remember:
 * - CAS loop: read, prepare privately, compareAndSet, retry on failure.
 * - Only the head is mutable; nodes are immutable. One CAS = one atomic change of the whole stack.
 * - A failed CAS means another thread made progress: that's what makes it lock-free (Q2).
 */
public final class Q1 {

    static final class Stack<E> {
        private static final class Node<E> {
            final E value;
            final Node<E> next;

            Node(E value, Node<E> next) {
                this.value = value;
                this.next = next;
            }
        }

        private final AtomicReference<Node<E>> head = new AtomicReference<>();

        void push(E value) {
            while (true) {
                Node<E> current = head.get();                          // 1. read
                Node<E> node = new Node<>(value, current);             // 2. prepare
                if (head.compareAndSet(current, node)) {               // 3. swap if unchanged
                    return;
                }                                                      // 4. otherwise retry
            }
        }

        E pop() {
            while (true) {
                Node<E> current = head.get();
                if (current == null) {
                    return null;
                }
                if (head.compareAndSet(current, current.next)) {
                    return current.value;
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Stack<Long> stack = new Stack<>();
        LongAdder pushedSum = new LongAdder();
        LongAdder poppedSum = new LongAdder();
        LongAdder poppedCount = new LongAdder();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            long base = t * 10_000_000L;
            threads.add(Thread.ofPlatform().start(() -> {
                for (long i = 0; i < 1_000_000; i++) {
                    stack.push(base + i);
                    pushedSum.add(base + i);
                    Long popped = stack.pop();                         // may be another thread's value
                    if (popped != null) {
                        poppedSum.add(popped);
                        poppedCount.increment();
                    }
                }
            }));
        }
        for (Thread thread : threads) {
            thread.join();
        }
        Long rest;
        while ((rest = stack.pop()) != null) {                         // anything left over
            poppedSum.add(rest);
            poppedCount.increment();
        }
        System.out.printf("popped %,d values; pushed sum %,d, popped sum %,d: %s%n", poppedCount.sum(),
                pushedSum.sum(), poppedSum.sum(), pushedSum.sum() == poppedSum.sum() ? "nothing lost" : "BROKEN");
        // popped 4,000,000 values; pushed sum 61,999,998,000,000, popped sum 61,999,998,000,000: nothing lost
    }
}
