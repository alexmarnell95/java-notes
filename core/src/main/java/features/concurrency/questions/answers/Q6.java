package features.concurrency.questions.answers;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Q6: BlockingQueue: producer and consumer.
 *
 * A BlockingQueue does all the waiting and signalling from threading Q7 for you. A bounded queue
 * (ArrayBlockingQueue) also gives BACK-PRESSURE: fast producers block when the queue is full, instead
 * of using unlimited memory.
 *
 * Poison pill: a special marker value meaning "no more work". The consumer stops when it takes one.
 * Send one per consumer, AFTER all the producers have finished.
 *
 *   put(e) / take()            : block (wait) until there's space / an element
 *   offer(e) / poll()          : return false / null immediately
 *   offer(e, t) / poll(t)      : wait up to a timeout
 *
 * Remember:
 * - BlockingQueue is the standard way to hand work between threads.
 * - Bounded (ArrayBlockingQueue) for back-pressure. LinkedBlockingQueue is UNBOUNDED by default, which
 *   can hide a slow consumer until you run out of memory.
 * - Other variants: PriorityBlockingQueue, DelayQueue, SynchronousQueue (a direct hand-off with no capacity).
 */
public final class Q6 {

    private static final String POISON_PILL = "__STOP__";

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(2);
        ExecutorService producers = Executors.newFixedThreadPool(2);
        for (String name : new String[] {"P1", "P2"}) {
            producers.submit(() -> {
                for (int i = 1; i <= 3; i++) {
                    queue.put(name + "-" + i);    // blocks while the queue is full
                }
                return null;
            });
        }

        Thread consumer = new Thread(() -> {
            try {
                while (true) {
                    String item = queue.take();   // blocks while empty
                    if (item.equals(POISON_PILL)) {
                        break;
                    }
                    System.out.println("consumed " + item);
                }
                System.out.println("consumer stopped");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        consumer.start();

        producers.shutdown();
        producers.awaitTermination(5, TimeUnit.SECONDS); // all real items are queued...
        queue.put(POISON_PILL);                          // ...then tell the consumer to stop
        consumer.join();
    }
}
