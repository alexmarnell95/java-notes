package features.concurrency.examples;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * BlockingQueue: hand work from producer threads to consumer threads. The queue does all the waiting and
 * locking, so there's no wait/notify to get wrong.
 *
 *              Waits     Gives up at once    Waits up to a time limit
 *   add        put       offer (false)       offer(e, time, unit)
 *   take       take      poll (null)         poll(time, unit)
 *
 * A "poison pill" is a special item meaning "no more work". Add it only after EVERY producer has finished,
 * and one for each consumer.
 */
public final class BlockingQueueExample {

    private static final int POISON_PILL = -1;

    static Thread producer(BlockingQueue<Integer> queue, int from, int to) {
        Thread thread = new Thread(() -> {
            try {
                for (int i = from; i <= to; i++) {
                    queue.put(i);                      // waits if full
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        thread.start();
        return thread;
    }

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(3); // small, so producers have to wait
        AtomicInteger sum = new AtomicInteger();
        Thread consumer = new Thread(() -> {
            try {
                int item;
                while ((item = queue.take()) != POISON_PILL) {      // waits if empty
                    sum.addAndGet(item);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        consumer.start();

        Thread low = producer(queue, 1, 10);
        Thread high = producer(queue, 11, 20);
        low.join();
        high.join();
        queue.put(POISON_PILL);                        // both have finished, so this is certain to be last
        consumer.join();
        System.out.println(sum.get());                 // 210: every item from both producers

        System.out.println(queue.offer(1) + " " + queue.poll() + " " + queue.poll()); // true 1 null: no waiting
    }
}
