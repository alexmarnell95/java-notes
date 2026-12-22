package algorithms.queue.examples;

/**
 * A queue of linked nodes: add at the tail, take from the head, both O(1). The other way round, taking from the tail would
 * need a walk to find the node before it.
 *
 * The two easy mistakes are both about an empty queue: the first offer must set head AND tail, and polling the last element
 * must clear tail. Otherwise the next offer is linked to a node that's no longer in the queue.
 */
public final class LinkedQueueExample {

    private static final class Node {
        final int value;
        Node next;

        Node(int value) {
            this.value = value;
        }
    }

    private Node head;                       // take from here
    private Node tail;                       // add here

    void offer(int value) {
        Node node = new Node(value);
        if (tail == null) {
            head = node;                     // was empty
        } else {
            tail.next = node;
        }
        tail = node;
    }

    Integer poll() {                         // Integer, not int, so it can be null when empty
        if (head == null) {
            return null;
        }
        int value = head.value;
        head = head.next;
        if (head == null) {
            tail = null;                     // now empty
        }
        return value;
    }

    Integer peek() {
        return head == null ? null : head.value;
    }

    public static void main(String[] args) {
        LinkedQueueExample queue = new LinkedQueueExample();
        queue.offer(1);
        queue.offer(2);
        System.out.println(queue.peek() + " " + queue.poll() + " " + queue.poll() + " " + queue.poll()); // 1 1 2 null
        queue.offer(3);                      // works after being emptied
        System.out.println(queue.poll());    // 3
    }
}
