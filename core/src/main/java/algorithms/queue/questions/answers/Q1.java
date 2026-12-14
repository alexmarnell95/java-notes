package algorithms.queue.questions.answers;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Q1: FIFO and the Queue methods.
 *
 * FIFO = First In, First Out, like a queue at a shop. You add at the TAIL and remove from the HEAD.
 * Uses: task and job queues (ExecutorService), messages between threads (BlockingQueue), breadth-first
 * search (graphs), print queues, buffering network data.
 *
 *              throws an exception    returns a special value
 *   insert     add(e)                 offer(e)   (false if full)
 *   remove     remove()               poll()     (null if empty)
 *   examine    element()              peek()     (null if empty)
 *
 * Implementations: ArrayDeque (the general-purpose choice), LinkedList (when you need nulls),
 * PriorityQueue (ordered by priority, not FIFO: see heap), ArrayBlockingQueue or LinkedBlockingQueue
 * (between threads: see concurrency).
 *
 * Remember:
 * - Use offer/poll/peek and check the result. add/remove/element throw when full or empty.
 * - ArrayDeque is both the best stack AND the best queue in the JDK.
 */
public final class Q1 {

    public static void main(String[] args) {
        Queue<String> queue = new ArrayDeque<>();
        queue.offer("first");
        queue.offer("second");
        queue.offer("third");
        System.out.println(queue.peek());   // first
        System.out.println(queue.poll());   // first
        System.out.println(queue.poll());   // second
        System.out.println(queue.poll());   // third
        System.out.println(queue.poll());   // null: empty, no exception
        try {
            queue.remove();
        } catch (java.util.NoSuchElementException e) {
            System.out.println("remove() on empty: NoSuchElementException");
        }
    }
}
