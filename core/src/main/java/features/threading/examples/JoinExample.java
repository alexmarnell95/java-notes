package features.threading.examples;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * join(): wait for a thread to finish. It also guarantees that everything the thread wrote is visible to you
 * afterwards (a "happens-before" relationship).
 *
 * With several threads: start them ALL first, then join them all. Joining inside the first loop would run
 * them one after another. Joining in order is fine, because join returns at once if a thread already ended.
 */
public final class JoinExample {

    public static void main(String[] args) throws InterruptedException {
        int[] lengths = new int[3];                             // each thread writes only its own slot
        String[] files = {"a.txt", "bb.txt", "ccc.txt"};

        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < files.length; i++) {
            int index = i;                                      // lambdas can't capture i, because it changes
            Thread thread = new Thread(() -> {
                try {
                    Thread.sleep(ThreadLocalRandom.current().nextInt(20, 80)); // random delay: 20 to 79 ms
                    lengths[index] = files[index].length();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            thread.start();
            threads.add(thread);
        }
        for (Thread thread : threads) {
            thread.join();                                      // blocks until this one has finished
        }
        System.out.println(Arrays.toString(lengths));           // [5, 6, 7]: all done, and all visible
    }
}
