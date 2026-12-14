package features.threading.examples;

/**
 * wait / notifyAll: wait for a condition inside synchronized, always in a while loop.
 */
public final class WaitNotifyExample {

    private static final Object LOCK = new Object();
    private static boolean ready;

    public static void main(String[] args) throws InterruptedException {
        Thread waiter = new Thread(() -> {
            synchronized (LOCK) {
                while (!ready) {                 // loop: guards against spurious wake-ups
                    try {
                        LOCK.wait();             // releases LOCK while waiting
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                System.out.println("condition met, continuing");
            }
        });
        waiter.start();
        Thread.sleep(50);
        synchronized (LOCK) {
            ready = true;
            LOCK.notifyAll();                    // wake waiters; they re-check the condition
        }
        waiter.join();
    }
}
