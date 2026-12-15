package algorithms.mpscqueue.examples;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * A bounded multi-producer, single-consumer queue over an array (the finished version from Q2/Q3).
 *
 * - Producers CLAIM a sequence with compare-and-set on tail (so two producers never get the same slot),
 *   then write the element into the slot with a release store. A non-null slot = published.
 * - The single consumer reads head (its own), waits for that slot to be non-null (getAcquire), takes the
 *   element, nulls the slot (release) and advances head (release, read by producers to check for space).
 * - Producers cache head to avoid reading it on every offer.
 * - The producers' fields (tail, headCache) and the consumer's (head) are padded onto separate cache
 *   lines (features/falsesharing Q2).
 * - A producer whose CAS fails backs off briefly before retrying (lockfreestack Q4): with 3 producers that
 *   doubled the throughput here (from ~10 to ~19 million messages a second).
 * Simplified from the designs in JCTools (MpscArrayQueue) and Agrona (ManyToOneConcurrentArrayQueue).
 */
public final class MpscArrayQueue<E> extends MpscFields {

    private final Object[] buffer;
    private final int mask;
    private final int capacity;

    private static final VarHandle SLOTS = MethodHandles.arrayElementVarHandle(Object[].class);
    private static final VarHandle TAIL;
    private static final VarHandle HEAD;

    static {
        try {
            TAIL = MethodHandles.lookup().findVarHandle(MpscTail.class, "tail", long.class);
            HEAD = MethodHandles.lookup().findVarHandle(MpscHead.class, "head", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public MpscArrayQueue(int capacity) {
        if (Integer.bitCount(capacity) != 1) {
            throw new IllegalArgumentException("capacity must be a power of two: " + capacity);
        }
        this.capacity = capacity;
        this.mask = capacity - 1;
        this.buffer = new Object[capacity];
    }

    /** Any thread. Returns false if the queue is full. */
    public boolean offer(E element) {
        if (element == null) {
            throw new NullPointerException("null elements are not allowed");
        }
        long claimed;
        int failures = 0;
        while (true) {
            claimed = tail;
            if (claimed - headCache >= capacity) {
                long currentHead = (long) HEAD.getAcquire(this);
                headCache = currentHead;
                if (claimed - currentHead >= capacity) {
                    return false;                                     // really full
                }
            }
            if (TAIL.compareAndSet(this, claimed, claimed + 1)) {      // claim the sequence
                break;
            }
            for (int i = 0, spins = 1 << Math.min(++failures, 6); i < spins; i++) {
                Thread.onSpinWait();                                   // back off (lockfreestack Q4)
            }
        }
        SLOTS.setRelease(buffer, (int) claimed & mask, element);       // publish: the slot becomes non-null
        return true;
    }

    /** The single consumer thread only. Returns null if nothing is ready. */
    @SuppressWarnings("unchecked")
    public E poll() {
        long currentHead = head;
        int index = (int) currentHead & mask;
        E element = (E) SLOTS.getAcquire(buffer, index);
        if (element == null) {
            if (currentHead != tail) {                                 // claimed but not yet published:
                do {                                                   // it will appear very soon
                    Thread.onSpinWait();
                    element = (E) SLOTS.getAcquire(buffer, index);
                } while (element == null);
            } else {
                return null;                                           // really empty
            }
        }
        SLOTS.setRelease(buffer, index, null);
        HEAD.setRelease(this, currentHead + 1);
        return element;
    }

    /** Approximate when other threads are active. */
    public int size() {
        return (int) (tail - head);
    }

    public static void main(String[] args) throws InterruptedException {
        MpscArrayQueue<String> queue = new MpscArrayQueue<>(16);
        Thread a = Thread.ofPlatform().start(() -> queue.offer("from A"));
        Thread b = Thread.ofPlatform().start(() -> queue.offer("from B"));
        a.join();
        b.join();
        System.out.println(queue.poll() + ", " + queue.poll() + ", " + queue.poll());   // from A, from B, null (or B first)
    }
}

// Class-hierarchy padding (see features/falsesharing Q2): superclass fields are laid out first.

class MpscPad0 {
    long p00, p01, p02, p03, p04, p05, p06, p07, p08, p09, p10, p11, p12, p13, p14, p15;
}

class MpscTail extends MpscPad0 {
    volatile long tail;                 // next sequence to claim (CAS by producers)
    volatile long headCache;            // producers' shared, possibly stale, copy of head
}

class MpscPad1 extends MpscTail {
    long p20, p21, p22, p23, p24, p25, p26, p27, p28, p29, p30, p31, p32, p33, p34, p35;
}

class MpscHead extends MpscPad1 {
    volatile long head;                 // next sequence to consume (written by the consumer only)
}

class MpscFields extends MpscHead {
    long p40, p41, p42, p43, p44, p45, p46, p47, p48, p49, p50, p51, p52, p53, p54, p55;
}
