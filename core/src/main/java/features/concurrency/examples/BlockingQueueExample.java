package features.concurrency.examples;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * BlockingQueue: hand work from producer threads to consumer threads. put/take wait when full/empty.
 */
public final class BlockingQueueExample {

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(10);

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    queue.put(i);                  // waits if full
                }
                queue.put(-1);                     // poison pill: "no more items"
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        producer.start();

        int item;
        while ((item = queue.take()) != -1) {      // waits if empty
            System.out.println("got " + item);
        }
        producer.join();
    }
}
