package features.threading.examples;

/**
 * Interruption: the polite way to ask a thread to stop.
 */
public final class InterruptExample {

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                while (true) {
                    Thread.sleep(1_000);         // blocking calls throw InterruptedException when interrupted
                }
            } catch (InterruptedException e) {
                System.out.println("interrupted: cleaning up and exiting");
                Thread.currentThread().interrupt(); // restore the flag for anyone further up
            }
        });
        worker.start();
        Thread.sleep(50);
        worker.interrupt();
        worker.join();
    }
}
