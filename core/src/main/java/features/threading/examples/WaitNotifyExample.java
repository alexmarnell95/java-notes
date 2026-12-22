package features.threading.examples;

/**
 * wait / notifyAll: pause until another thread changes something. wait() releases the lock while it waits,
 * and takes it back before returning.
 *
 * - Only call them while holding the lock (inside synchronized), or you get IllegalMonitorStateException.
 *   The lock also stops the condition changing between your check and your wait().
 * - Always wait in a WHILE loop: threads can wake up for no reason, or another thread may get there first.
 * - Use notifyAll, not notify: notify wakes one thread, which might be the wrong one.
 *
 * In real code, use a BlockingQueue or another java.util.concurrent class instead.
 */
public final class WaitNotifyExample {

    /** Cars wait for a free space, and leaving cars wait until there's one to remove. */
    static final class CarPark {
        private final int spaces;
        private int parked;

        CarPark(int spaces) {
            this.spaces = spaces;
        }

        synchronized void enter() throws InterruptedException {
            while (parked == spaces) {               // loop: check again after waking up
                wait();                              // same as this.wait(): full, so wait for a leave()
            }
            parked++;
            System.out.println("in,  parked " + parked);
            notifyAll();                             // something changed: wake everyone to re-check
        }

        synchronized void leave() throws InterruptedException {
            while (parked == 0) {
                wait();                              // empty, so wait for an enter()
            }
            parked--;
            System.out.println("out, parked " + parked);
            notifyAll();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        CarPark carPark = new CarPark(2);
        Thread arrivals = new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) {
                    carPark.enter();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        arrivals.start();
        for (int i = 0; i < 5; i++) {
            Thread.sleep(10);
            carPark.leave();
        }
        arrivals.join();
        // parked is never more than 2 or less than 0, and ends at 0
    }
}
