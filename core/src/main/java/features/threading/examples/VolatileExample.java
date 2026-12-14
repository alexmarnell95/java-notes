package features.threading.examples;

/**
 * volatile: a write by one thread is immediately visible to reads by other threads. Good for flags.
 * It does NOT make x++ atomic.
 */
public final class VolatileExample {

    private static volatile boolean stopRequested;

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            int loops = 0;
            while (!stopRequested) {
                loops++;
            }
            System.out.println("stopped after " + loops + " loops");
        });
        worker.start();
        Thread.sleep(50);
        stopRequested = true;
        worker.join();
    }
}
