package features.threading.examples;

/**
 * A race condition: the result depends on the timing of the threads. balance -= 1 looks like one step, but
 * it's three: READ balance, SUBTRACT 1, WRITE it back. If two threads read the same value, they both write
 * the same answer, and one update is lost.
 *
 * Fix it with synchronized (SynchronizedExample), or an AtomicInteger (concurrency/AtomicExample).
 */
public final class RaceConditionExample {

    static int balance = 1_000_000;

    public static void main(String[] args) throws InterruptedException {
        Runnable spend = () -> {
            for (int i = 0; i < 500_000; i++) {
                balance -= 1;                              // not atomic
            }
        };
        Thread a = new Thread(spend);
        Thread b = new Thread(spend);
        a.start();
        b.start();
        a.join();
        b.join();
        System.out.println("should be 0: " + balance);     // usually more than 0, and different every time
    }
}
