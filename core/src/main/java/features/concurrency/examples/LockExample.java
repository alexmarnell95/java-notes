package features.concurrency.examples;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * ReentrantLock: an explicit lock. What it adds to synchronized: tryLock (give up instead of waiting),
 * lockInterruptibly, a fair mode, and locking in one method but unlocking in another. The price: you must
 * unlock yourself, always in finally. "Reentrant" means the thread that holds it can take it again.
 *
 * Use synchronized unless you need one of those. (See ReadWriteLockExample for many readers, few writers.)
 */
public final class LockExample {

    /** Moving stock needs both shelves' locks. tryLock avoids deadlock if two moves go in opposite directions. */
    static final class Shelf {
        private final Lock lock = new ReentrantLock();
        private int boxes;

        Shelf(int boxes) {
            this.boxes = boxes;
        }

        boolean moveTo(Shelf target, int count) throws InterruptedException {
            if (!lock.tryLock(50, TimeUnit.MILLISECONDS)) {     // wait at most 50 ms
                return false;                                   // not locked, so nothing to unlock
            }
            try {
                if (!target.lock.tryLock(50, TimeUnit.MILLISECONDS)) {
                    return false;                               // the outer finally still releases our lock
                }
                try {
                    if (boxes < count) {
                        return false;
                    }
                    boxes -= count;
                    target.boxes += count;
                    return true;
                } finally {
                    target.lock.unlock();
                }
            } finally {
                lock.unlock();                                  // always, even if an exception is thrown
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Shelf a = new Shelf(100);
        Shelf b = new Shelf(100);
        System.out.println(a.moveTo(b, 500));                   // false: not enough boxes

        AtomicInteger moved = new AtomicInteger();
        Thread there = new Thread(() -> moveMany(a, b, moved));
        Thread back = new Thread(() -> moveMany(b, a, moved));  // the opposite direction, at the same time
        there.start();
        back.start();
        there.join();
        back.join();
        System.out.println("some moves worked: " + (moved.get() > 0)); // some moves worked: true
        System.out.println("total: " + (a.boxes + b.boxes));    // total: 200: nothing lost or created
    }

    private static void moveMany(Shelf from, Shelf to, AtomicInteger moved) {
        try {
            for (int i = 0; i < 1_000; i++) {
                if (from.moveTo(to, 1)) {
                    moved.incrementAndGet();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
