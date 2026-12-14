package features.concurrency.examples;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * ReentrantLock: an explicit lock. Always unlock in finally. tryLock lets you give up instead of waiting.
 */
public final class LockExample {

    private static final ReentrantLock LOCK = new ReentrantLock();
    private static int shared;

    static void increment() {
        LOCK.lock();
        try {
            shared++;
        } finally {
            LOCK.unlock();                            // always, even if an exception is thrown
        }
    }

    public static void main(String[] args) throws InterruptedException {
        increment();
        if (LOCK.tryLock(100, TimeUnit.MILLISECONDS)) { // wait at most 100 ms
            try {
                shared++;
            } finally {
                LOCK.unlock();
            }
        }
        System.out.println(shared); // 2
    }
}
