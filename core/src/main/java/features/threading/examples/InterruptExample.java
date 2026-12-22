package features.threading.examples;

import java.util.List;

/**
 * Interruption: the polite way to ask a thread to stop. interrupt() only sets a flag; the thread has to
 * notice it.
 * - Busy code checks Thread.currentThread().isInterrupted().
 * - Blocking calls (sleep, wait, join, take...) throw InterruptedException, and CLEAR the flag as they do.
 *
 * So when you catch InterruptedException, set the flag again with Thread.currentThread().interrupt()
 * ("restore the interrupt flag"), or the code further up never finds out it was asked to stop. An empty
 * catch block makes a thread that can't be stopped.
 */
public final class InterruptExample {

    public static void main(String[] args) throws InterruptedException {
        Thread busy = new Thread(() -> {
            long sum = 0;
            while (!Thread.currentThread().isInterrupted()) { // no blocking call, so check the flag
                sum++;
            }
            System.out.println("busy worker stopped: " + (sum > 0)); // busy worker stopped: true
        });

        Thread sleepy = new Thread(() -> {
            int rounds = 0;
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    rounds++;
                    Thread.sleep(1_000);
                } catch (InterruptedException e) {
                    System.out.println("flag after catch: " + Thread.currentThread().isInterrupted()); // flag after catch: false
                    Thread.currentThread().interrupt();       // restore it, so the loop condition ends the loop
                }
            }
            System.out.println("sleepy worker stopped in round " + rounds); // sleepy worker stopped in round 1
        });

        for (Thread worker : List.of(busy, sleepy)) {
            worker.start();
            Thread.sleep(50);
            worker.interrupt();
            worker.join();
        }
    }
}
