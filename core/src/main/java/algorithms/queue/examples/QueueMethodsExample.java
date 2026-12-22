package algorithms.queue.examples;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Queue: FIFO, first in, first out. Used for work waiting its turn, messages between threads, and breadth-first search.
 *
 *            Throws an exception     Returns false or null
 *   add      add(e)                  offer(e)      false if a fixed-size queue is full
 *   take     remove()                poll()        null if empty
 *   look     element()               peek()        null if empty
 *
 * Being empty is normal for a queue, so you'll usually want the second column.
 *
 * Which one? ArrayDeque by default. PriorityQueue for "most important first". ArrayBlockingQueue between threads.
 */
public final class QueueMethodsExample {

    public static void main(String[] args) {
        BlockingQueue<String> lift = new ArrayBlockingQueue<>(2);     // room for two
        System.out.println(lift.offer("Ann") + " " + lift.offer("Ben") + " " + lift.offer("Cat")); // true true false
        try {
            lift.add("Cat");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());                       // Queue full
        }
        System.out.println(lift.peek() + " " + lift.poll() + " " + lift.poll()); // Ann Ann Ben

        System.out.println(lift.poll() + " " + lift.peek());          // null null
        for (Runnable attempt : List.<Runnable>of(lift::remove, lift::element)) {
            try {
                attempt.run();
            } catch (NoSuchElementException e) {
                System.out.println("empty");                          // empty
            }
        }
    }
}
