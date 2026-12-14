package features.concurrency.questions.answers;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Q5: ReentrantLock and ReadWriteLock.
 *
 * ReentrantLock does what synchronized does, plus:
 * - tryLock() / tryLock(timeout): give up instead of waiting for ever, which helps avoid deadlock
 * - lockInterruptibly(): waiting for the lock can be interrupted
 * - fairness: new ReentrantLock(true) hands the lock to the longest-waiting thread
 * - Conditions: several wait sets per lock (lock.newCondition()), instead of one wait/notify set per object
 * The cost: you MUST unlock in a finally block yourself.
 *
 * ReadWriteLock: many readers OR one writer at a time. A big win when reads far outnumber writes.
 *
 * Remember:
 * - Pattern: lock.lock(); try { ... } finally { lock.unlock(); }. With tryLock, only unlock if it
 *   returned true.
 * - Use synchronized for simple cases. Reach for ReentrantLock when you need one of its extra features.
 * - For read-mostly data, also consider StampedLock (optimistic reads), or an immutable snapshot that
 *   you swap with an AtomicReference.
 */
public final class Q5 {

    static final class Account {
        private final Lock lock = new ReentrantLock();
        private long balance;

        Account(long balance) {
            this.balance = balance;
        }

        boolean transferTo(Account target, long amount) throws InterruptedException {
            if (!lock.tryLock(100, TimeUnit.MILLISECONDS)) {
                return false;                                   // couldn't get our own lock in time
            }
            try {
                if (!target.lock.tryLock(100, TimeUnit.MILLISECONDS)) {
                    return false;                               // give up rather than risk deadlock
                }
                try {
                    if (balance < amount) {
                        return false;
                    }
                    balance -= amount;
                    target.balance += amount;
                    return true;
                } finally {
                    target.lock.unlock();
                }
            } finally {
                lock.unlock();
            }
        }
    }

    static final class ReadMostlyCache {
        private final ReentrantReadWriteLock rw = new ReentrantReadWriteLock();
        private final Map<String, String> data = new HashMap<>();

        String get(String key) {
            rw.readLock().lock();                               // many readers at once
            try {
                return data.get(key);
            } finally {
                rw.readLock().unlock();
            }
        }

        void put(String key, String value) {
            rw.writeLock().lock();                              // exclusive
            try {
                data.put(key, value);
            } finally {
                rw.writeLock().unlock();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Account a = new Account(100);
        Account b = new Account(50);
        System.out.println("transfer 30: " + a.transferTo(b, 30) + " -> a=" + a.balance + " b=" + b.balance);
        System.out.println("transfer 500: " + a.transferTo(b, 500));

        ReadMostlyCache cache = new ReadMostlyCache();
        cache.put("greeting", "hello");
        System.out.println("cache: " + cache.get("greeting"));
    }
}
