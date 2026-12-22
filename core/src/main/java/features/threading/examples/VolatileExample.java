package features.threading.examples;

/**
 * volatile: a write by one thread is immediately visible to reads by other threads. Good for flags that one
 * thread sets and others read.
 *
 * Without it, this loop might never stop: the JIT compiler is allowed to read the field once, and turn the
 * loop into while (true). (Try removing volatile.)
 *
 * It does NOT make x++ atomic. Two threads can still both read 5 and both write 6. Use AtomicInteger or a lock.
 */
public final class VolatileExample {

    private static volatile boolean stopRequested;

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            long loops = 0;
            while (!stopRequested) {
                loops++;
            }
            System.out.println("stopped, after some loops: " + (loops > 0)); // stopped, after some loops: true
        });
        worker.start();
        Thread.sleep(50);
        stopRequested = true;
        worker.join();
    }
}
