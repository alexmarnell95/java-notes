package features.threading.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Q3: join and sleep.
 *
 * join() blocks until the thread finishes. It ALSO guarantees VISIBILITY: everything the finished
 * thread wrote is visible to the joining thread afterwards (a "happens-before" relationship). So reading
 * results that workers stored is safe after join().
 *
 * Remember:
 * - Start ALL threads first, then join them all. Starting and joining one at a time would run them in
 *   sequence, which isn't concurrent at all.
 * - sleep() pauses the CURRENT thread and does NOT release any locks it holds.
 * - Both sleep() and join() throw InterruptedException (Q8).
 * - join(millis) waits at most that long. Check isAlive() afterwards to see whether it actually finished.
 */
public final class Q3 {

    public static void main(String[] args) throws InterruptedException {
        List<Thread> workers = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            int id = i;
            Thread worker = new Thread(() -> {
                int ms = ThreadLocalRandom.current().nextInt(50, 300);
                try {
                    Thread.sleep(ms);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                System.out.println("worker " + id + " done after " + ms + " ms");
            });
            workers.add(worker);
            worker.start();                 // start them all...
        }
        for (Thread worker : workers) {
            worker.join();                  // ...then wait for them all
        }
        System.out.println("all done");
    }
}
