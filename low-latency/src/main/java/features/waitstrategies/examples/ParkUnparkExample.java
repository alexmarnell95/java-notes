package features.waitstrategies.examples;

import java.util.concurrent.locks.LockSupport;

/**
 * Park until another thread unparks you: no CPU while waiting, but ~10-50 us to wake up.
 */
public final class ParkUnparkExample {

    private static volatile String message;

    public static void main(String[] args) throws InterruptedException {
        Thread waiter = new Thread(() -> {
            while (message == null) {
                LockSupport.park();            // may also return spuriously: always re-check in a loop
            }
            System.out.println("got: " + message);   // got: hello
        });
        waiter.start();
        Thread.sleep(10);
        message = "hello";                     // publish first...
        LockSupport.unpark(waiter);            // ...then wake it
        waiter.join();
    }
}
