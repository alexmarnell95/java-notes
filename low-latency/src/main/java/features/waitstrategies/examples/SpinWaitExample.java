package features.waitstrategies.examples;

/**
 * Busy-spin until a flag changes: lowest latency, but a whole core. Always use Thread.onSpinWait().
 */
public final class SpinWaitExample {

    private static volatile boolean ready;

    public static void main(String[] args) throws InterruptedException {
        Thread waiter = new Thread(() -> {
            long spins = 0;
            while (!ready) {
                Thread.onSpinWait();          // PAUSE instruction: kinder to the CPU and the other hyperthread
                spins++;
            }
            System.out.println("saw the flag after " + (spins > 0 ? "spinning" : "no wait"));
        });
        waiter.start();
        Thread.sleep(10);
        ready = true;
        waiter.join();
    }
}
