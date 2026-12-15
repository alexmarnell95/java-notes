package features.memorymodel.examples;

/**
 * A volatile flag to stop another thread. Without volatile, the worker might never see the change.
 */
public final class VolatileFlagExample {

    private static volatile boolean running = true;

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            long loops = 0;
            while (running) {               // a volatile read every time round the loop
                loops++;
            }
            System.out.println("worker stopped");
        });
        worker.start();
        Thread.sleep(100);
        running = false;                     // visible to the worker straight away
        worker.join();
    }
}
