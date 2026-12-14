package features.threading.questions.answers;

/**
 * Q8: Interrupting a thread.
 *
 * Java has no safe way to force-stop a thread (Thread.stop() is gone). Interruption is a POLITE request:
 * interrupt() sets a flag, and blocking calls (sleep, wait, join, BlockingQueue.take...) respond by
 * throwing InterruptedException. The thread itself decides how to stop.
 *
 * Restoring the flag: when InterruptedException is thrown, the interrupt flag is CLEARED. If you catch
 * it and can't stop right there (e.g. you're inside a helper method), call
 * Thread.currentThread().interrupt() to set the flag again. Code further up then still knows a stop was
 * requested. Swallowing it means the thread may never stop.
 *
 * Remember:
 * - Never write an empty catch (InterruptedException e) {}. Either let it propagate (declare throws),
 *   or restore the flag and exit.
 * - A loop that doesn't block should check Thread.currentThread().isInterrupted() itself.
 * - Thread.interrupted() (static) checks AND clears the flag. isInterrupted() only checks it.
 */
public final class Q8 {

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            int iteration = 0;
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("working " + ++iteration);
                try {
                    Thread.sleep(40);
                } catch (InterruptedException e) {
                    System.out.println("interrupted while sleeping; flag is now " + Thread.currentThread().isInterrupted());
                    Thread.currentThread().interrupt();          // restore it, so the loop condition sees it
                }
            }
            System.out.println("clean shutdown");
        });
        worker.start();
        Thread.sleep(150);
        worker.interrupt();
        worker.join();
    }
}
