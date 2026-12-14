package algorithms.queue.questions.answers;

/**
 * Q2: A linked queue.
 *
 * Add at the TAIL, remove from the HEAD, so both ends are O(1) with a singly linked list. (Removing
 * from the tail would be O(n), so the direction matters.)
 *
 * Remember:
 * - Queue as a linked list: offer = addLast, poll = removeFirst.
 * - When the last element is removed, the tail must become null too (linked list Q2).
 */
public final class Q2 {

    static final class LinkedQueue<E> {
        private static final class Node<E> {
            final E value;
            Node<E> next;

            Node(E value) {
                this.value = value;
            }
        }

        private Node<E> head;
        private Node<E> tail;
        private int size;

        boolean offer(E value) {
            Node<E> node = new Node<>(value);
            if (tail == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
            size++;
            return true;
        }

        E poll() {
            if (head == null) {
                return null;
            }
            E value = head.value;
            head = head.next;
            if (head == null) {
                tail = null;
            }
            size--;
            return value;
        }

        E peek() {
            return head == null ? null : head.value;
        }

        int size() {
            return size;
        }
    }

    public static void main(String[] args) {
        LinkedQueue<String> queue = new LinkedQueue<>();
        queue.offer("job-1");
        queue.offer("job-2");
        System.out.println(queue.poll() + ", size " + queue.size());   // job-1, size 1
        queue.offer("job-3");
        System.out.println(queue.poll() + " " + queue.poll() + " " + queue.poll()); // job-2 job-3 null
    }
}
