package algorithms.queue.examples;

import java.util.NoSuchElementException;

/**
 * A circular queue that grows. When it's full, the elements may be wrapped round the end of the array:
 *
 *   [E, F, C, D]  with head at 2 means C, D, E, F
 *
 * Arrays.copyOf would give [E, F, C, D, _, _, _, _], with the free space in the middle of the queue. So copy in QUEUE order,
 * starting from head, into slot 0 onwards, then reset head. offer is O(1) amortised. This is how ArrayDeque works.
 */
public final class GrowableQueueExample {

    private char[] slots = new char[4];
    private int head;                                        // the next slot to read
    private int size;                                        // the next to write is (head + size) % length

    void offer(char value) {
        if (size == slots.length) {
            char[] bigger = new char[size * 2];
            for (int i = 0; i < size; i++) {
                bigger[i] = slots[(head + i) % slots.length]; // the i-th element of the queue
            }
            slots = bigger;
            head = 0;
        }
        slots[(head + size) % slots.length] = value;
        size++;
    }

    char poll() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        char value = slots[head];
        head = (head + 1) % slots.length;
        size--;
        return value;
    }

    public static void main(String[] args) {
        GrowableQueueExample queue = new GrowableQueueExample();
        for (char c : "ABCD".toCharArray()) {
            queue.offer(c);
        }
        queue.poll();
        queue.poll();
        queue.offer('E');                                    // these two wrap round to slots 0 and 1
        queue.offer('F');
        System.out.println(new String(queue.slots));         // EFCD
        queue.offer('G');                                    // grows
        System.out.println(new String(queue.slots, 0, 5));   // CDEFG
        StringBuilder order = new StringBuilder();
        while (queue.size > 0) {
            order.append(queue.poll());
        }
        System.out.println(order);                           // CDEFG
    }
}
