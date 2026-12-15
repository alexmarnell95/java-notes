package algorithms.ringbuffer.examples;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.function.Consumer;

/**
 * A bounded single-producer, single-consumer queue (the finished version from the questions).
 *
 * - Power-of-two capacity: slot = sequence & mask.
 * - tail: next sequence to write (written ONLY by the producer). head: next to read (ONLY the consumer).
 * - Publish with setRelease, read the other side's sequence with getAcquire: no locks, no CAS.
 * - Each side caches the other's sequence and re-reads it only when the ring looks full/empty.
 * - head and tail are padded onto their own cache lines (class-hierarchy padding).
 *
 * offer() must only ever be called by ONE producer thread, and poll()/drain() by ONE consumer thread.
 */
public final class SpscRingBuffer<E> extends SpscRingBufferFields {

    private final Object[] buffer;
    private final int mask;
    private final int capacity;

    public SpscRingBuffer(int capacity) {
        if (Integer.bitCount(capacity) != 1) {
            throw new IllegalArgumentException("capacity must be a power of two: " + capacity);
        }
        this.capacity = capacity;
        this.mask = capacity - 1;
        this.buffer = new Object[capacity];
    }

    /** Producer thread only. Returns false if the ring is full. */
    public boolean offer(E element) {
        if (element == null) {
            throw new NullPointerException("null elements are not allowed");
        }
        long currentTail = tail;                                       // plain: only we write it
        if (currentTail - headCache >= capacity) {
            headCache = (long) HEAD.getAcquire(this);                  // refresh only when it looks full
            if (currentTail - headCache >= capacity) {
                return false;
            }
        }
        buffer[(int) currentTail & mask] = element;                    // 1. write the element...
        TAIL.setRelease(this, currentTail + 1);                        // 2. ...then publish it
        return true;
    }

    /** Consumer thread only. Returns null if the ring is empty. */
    @SuppressWarnings("unchecked")
    public E poll() {
        long currentHead = head;
        if (currentHead >= tailCache) {
            tailCache = (long) TAIL.getAcquire(this);                  // refresh only when it looks empty
            if (currentHead >= tailCache) {
                return null;
            }
        }
        int index = (int) currentHead & mask;
        E element = (E) buffer[index];
        buffer[index] = null;                                          // let the GC have it
        HEAD.setRelease(this, currentHead + 1);                        // the slot can be reused
        return element;
    }

    /** Consumer thread only. Hands every available element to the handler, then publishes once. */
    @SuppressWarnings("unchecked")
    public int drain(Consumer<? super E> handler) {
        long currentHead = head;
        long available = (long) TAIL.getAcquire(this);
        tailCache = available;
        int count = (int) (available - currentHead);
        for (long sequence = currentHead; sequence < available; sequence++) {
            int index = (int) sequence & mask;
            E element = (E) buffer[index];
            buffer[index] = null;
            handler.accept(element);
        }
        if (count > 0) {
            HEAD.setRelease(this, available);
        }
        return count;
    }

    /** Approximate when called while other threads are active. */
    public int size() {
        return (int) ((long) TAIL.getAcquire(this) - (long) HEAD.getAcquire(this));
    }

    public int capacity() {
        return capacity;
    }

    static final VarHandle HEAD;
    static final VarHandle TAIL;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            HEAD = lookup.findVarHandle(SpscHead.class, "head", long.class);
            TAIL = lookup.findVarHandle(SpscTail.class, "tail", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
}

// Class-hierarchy padding (see features/falsesharing Q2): superclass fields are laid out first.

class SpscPad0 {
    long p00, p01, p02, p03, p04, p05, p06, p07, p08, p09, p10, p11, p12, p13, p14, p15;
}

class SpscTail extends SpscPad0 {
    long tail;                  // written by the producer
    long headCache;             // the producer's copy of head
}

class SpscPad1 extends SpscTail {
    long p20, p21, p22, p23, p24, p25, p26, p27, p28, p29, p30, p31, p32, p33, p34, p35;
}

class SpscHead extends SpscPad1 {
    long head;                  // written by the consumer
    long tailCache;             // the consumer's copy of tail
}

class SpscRingBufferFields extends SpscHead {
    long p40, p41, p42, p43, p44, p45, p46, p47, p48, p49, p50, p51, p52, p53, p54, p55;
}
