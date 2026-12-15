package algorithms.lockfreestack.questions.answers;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicStampedReference;

/**
 * Q3: The ABA problem.
 *
 * compareAndSet checks that head is the SAME REFERENCE as before, not that NOTHING HAPPENED. If head
 * goes A -> B -> A in between, the CAS can't tell, and succeeds based on stale information:
 *   Thread 1 (pop):  reads head = A, and A.next = B. Prepares CAS(A -> B). Then it's paused.
 *   Thread 2:        pop A, pop B (B is now free), push A again (reusing node A): head = A, A.next = null.
 *   Thread 1 wakes:  CAS(expected A, new B) SUCCEEDS, because head is A again. Head is now B, a node
 *                    that was removed: the stack is corrupted (B "comes back", and whatever was pushed
 *                    in between is lost).
 * Below, that interleaving is replayed step by step in one thread (with mutable, reused nodes), so the
 * result is deterministic.
 *
 * Why Q1's stack is safe in Java: it creates a NEW node for every push and never reuses nodes. While
 * thread 1 still holds a reference to node A, the GC can't free or recycle it, so "A again" can only
 * mean the same push, never a different one. ABA appears when nodes ARE reused: object pools,
 * free-lists, off-heap memory, indexes into an array, or in C/C++ where freed memory gets reused.
 *
 * Fixes:
 * - Don't reuse nodes (the GC solves it).
 * - A VERSION STAMP that changes on every update: AtomicStampedReference compares the reference AND an
 *   int stamp, so A(stamp 1) and A(stamp 3) differ. (Off-heap: pack a counter with the index in one long.)
 * - Hazard pointers / epoch-based reclamation (C++), or LL/SC instructions on some CPUs.
 *
 * Remember:
 * - CAS checks "same value", not "unchanged". A -> B -> A fools it.
 * - It needs node REUSE. With new nodes and a GC, Java's Treiber stack is safe.
 * - With reuse (pools, indexes, off-heap), add a version stamp: AtomicStampedReference.
 */
public final class Q3 {

    static final class Node {
        final String name;
        Node next;                                              // mutable: nodes are reused (like a pool)

        Node(String name) {
            this.name = name;
        }
    }

    static String describe(Node head) {
        StringBuilder text = new StringBuilder();
        for (Node n = head; n != null; n = n.next) {
            text.append(n.name).append(" -> ");
        }
        return text.append("null").toString();
    }

    public static void main(String[] args) {
        Node a = new Node("A");
        Node b = new Node("B");
        Node c = new Node("C");
        a.next = b;
        b.next = c;
        AtomicReference<Node> head = new AtomicReference<>(a);
        System.out.println("start:                        " + describe(head.get()));

        Node seenHead = head.get();                             // thread 1 starts a pop...
        Node seenNext = seenHead.next;                          // ...and prepares CAS(A -> B), then pauses

        head.compareAndSet(a, b);                               // thread 2 pops A
        head.compareAndSet(b, c);                               // thread 2 pops B
        a.next = c;                                             // thread 2 pushes A again (reused node)
        head.compareAndSet(c, a);
        System.out.println("after thread 2's operations:  " + describe(head.get()));

        boolean swapped = head.compareAndSet(seenHead, seenNext);   // thread 1 resumes
        System.out.println("thread 1's stale CAS succeeded? " + swapped + "  ->  " + describe(head.get())
                + "   (B was already popped!)");

        // the same interleaving with a version stamp
        a.next = b;
        AtomicStampedReference<Node> stamped = new AtomicStampedReference<>(a, 0);
        int[] stampHolder = new int[1];
        Node seen = stamped.get(stampHolder);
        int seenStamp = stampHolder[0];                         // thread 1 reads A with stamp 0
        stamped.compareAndSet(a, b, 0, 1);                      // thread 2: pop A   (stamp 1)
        stamped.compareAndSet(b, c, 1, 2);                      // thread 2: pop B   (stamp 2)
        stamped.compareAndSet(c, a, 2, 3);                      // thread 2: push A  (stamp 3)
        boolean stampedSwap = stamped.compareAndSet(seen, b, seenStamp, seenStamp + 1);
        System.out.println("with AtomicStampedReference: stale CAS succeeded? " + stampedSwap + " (stamp is now "
                + stamped.getStamp() + ", thread 1 expected " + seenStamp + ")");
        // start:                        A -> B -> C -> null
        // after thread 2's operations:  A -> C -> null
        // thread 1's stale CAS succeeded? true  ->  B -> C -> null   (B was already popped!)
        // with AtomicStampedReference: stale CAS succeeded? false (stamp is now 3, thread 1 expected 0)
    }
}
