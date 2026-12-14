package features.concurrency.examples;

import java.util.concurrent.CountDownLatch;

/**
 * CountDownLatch: wait until N events have happened.
 */
public final class CountDownLatchExample {

    public static void main(String[] args) throws InterruptedException {
        int workers = 3;
        CountDownLatch done = new CountDownLatch(workers);
        for (int i = 1; i <= workers; i++) {
            int id = i;
            new Thread(() -> {
                System.out.println("worker " + id + " finished");
                done.countDown();                  // one event happened
            }).start();
        }
        done.await();                              // blocks until the count reaches 0
        System.out.println("all workers finished");
    }
}
