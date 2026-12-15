package features.varhandles.questions.answers;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * Q2: The access modes: plain, opaque, acquire/release, volatile.
 *
 * From weakest (cheapest) to strongest:
 *
 * PLAIN          get / set
 *   An ordinary field access. No guarantees between threads: may be reordered, hoisted out of loops, or
 *   never become visible (memory model Q1). Use for data that only one thread touches, or that is
 *   published by a stronger access later.
 *
 * OPAQUE         getOpaque / setOpaque
 *   Each access really happens (no hoisting or caching), and accesses to the SAME variable stay in
 *   order. No ordering with OTHER variables. Enough for a "stop" flag, or a progress counter read only
 *   for monitoring, where you don't need other data to come with it.
 *
 * RELEASE/ACQUIRE   setRelease / getAcquire   (Q4)
 *   setRelease: no earlier read or write can move AFTER it. getAcquire: no later read or write can move
 *   BEFORE it. Together: a release write seen by an acquire read publishes everything written before the
 *   release (the "piggybacking" from memory model Q2). This is all a single-producer hand-off needs. It
 *   is also called a "lazySet" or "ordered" write (AtomicLong.lazySet, Agrona's putLongOrdered).
 *
 * VOLATILE       getVolatile / setVolatile (and a volatile field's normal reads and writes)
 *   Acquire/release PLUS a single global order of all volatile accesses (sequential consistency). This
 *   stops a volatile WRITE followed by a volatile READ of another variable from being reordered
 *   (memory model Q3). On x86 that costs a full fence after each volatile write.
 *
 * Also: compareAndSet and getAndAdd are volatile-strength by default. getAndAddRelease, getAndAddAcquire,
 * compareAndExchangeAcquire and others are weaker (and sometimes cheaper) versions.
 *
 * On x86, plain, opaque and release WRITES compile to the same plain store (x86 already keeps stores in
 * order), and all reads are plain loads. Only the volatile write adds a fence. They differ in what the JIT
 * may do (and on ARM, in what the CPU does).
 *
 * Remember:
 * - plain < opaque < release/acquire < volatile. Pick the weakest that's correct.
 * - Hand-offs and single-writer counters only need release/acquire.
 * - Volatile is needed for Dekker-style "write mine, then read yours" logic (memory model Q3).
 * - When in doubt, use volatile: weaker modes are an optimisation, and subtle to get right.
 */
public final class Q2 {

    private long value;
    private static final VarHandle VALUE;

    static {
        try {
            VALUE = MethodHandles.lookup().findVarHandle(Q2.class, "value", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static void main(String[] args) {
        Q2 holder = new Q2();
        VALUE.set(holder, 1L);                                   // plain
        System.out.println("plain:    " + (long) VALUE.get(holder));
        VALUE.setOpaque(holder, 2L);
        System.out.println("opaque:   " + (long) VALUE.getOpaque(holder));
        VALUE.setRelease(holder, 3L);
        System.out.println("acquire:  " + (long) VALUE.getAcquire(holder));
        VALUE.setVolatile(holder, 4L);
        System.out.println("volatile: " + (long) VALUE.getVolatile(holder));
        // In one thread, every mode behaves the same: the modes only differ in what OTHER threads may see.
        // plain:    1 / opaque:   2 / acquire:  3 / volatile: 4
    }
}
