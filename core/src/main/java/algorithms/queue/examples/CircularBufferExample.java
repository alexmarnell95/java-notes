package algorithms.queue.examples;

/**
 * A bounded circular buffer (ring buffer) of ints: head and tail wrap around a fixed array.
 * Power-of-two capacity, so "& mask" replaces "% capacity". Sequence counters tell full from empty.
 */
public final class CircularBufferExample {

    private final int[] slots;
    private final int mask;
    private long head;          // total number polled
    private long tail;          // total number offered

    CircularBufferExample(int capacityPowerOfTwo) {
        if (Integer.bitCount(capacityPowerOfTwo) != 1) {
            throw new IllegalArgumentException("capacity must be a power of two");
        }
        slots = new int[capacityPowerOfTwo];
        mask = capacityPowerOfTwo - 1;
    }

    boolean offer(int value) {
        if (tail - head == slots.length) {
            return false;                        // full
        }
        slots[(int) (tail++ & mask)] = value;
        return true;
    }

    int poll() {
        if (head == tail) {
            throw new IllegalStateException("empty");
        }
        return slots[(int) (head++ & mask)];
    }

    boolean isEmpty() {
        return head == tail;
    }

    public static void main(String[] args) {
        CircularBufferExample ring = new CircularBufferExample(4);
        for (int i = 1; i <= 5; i++) {
            System.out.println("offer " + i + ": " + ring.offer(i));   // 5th is false
        }
        System.out.println("poll " + ring.poll());                    // 1
        System.out.println("offer 6: " + ring.offer(6));              // true (reuses slot 0)
        while (!ring.isEmpty()) {
            System.out.print(ring.poll() + " ");                      // 2 3 4 6
        }
        System.out.println();
    }
}
