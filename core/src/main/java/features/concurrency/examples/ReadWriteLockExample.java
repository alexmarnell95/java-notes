package features.concurrency.examples;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * ReadWriteLock: many threads can hold the READ lock together, but the WRITE lock is exclusive: no readers
 * and no other writers. Worth it when reads are common, writes are rare, and each read takes a while.
 */
public final class ReadWriteLockExample {

    static final class PriceList {
        private final Map<String, Integer> prices = new HashMap<>();   // not thread-safe: the locks protect it
        private final ReadWriteLock locks = new ReentrantReadWriteLock();

        int total(List<String> products) {
            locks.readLock().lock();                                   // other readers can carry on
            try {
                int total = 0;
                for (String product : products) {
                    total += prices.getOrDefault(product, 0);
                }
                return total;
            } finally {
                locks.readLock().unlock();
            }
        }

        void setPrice(String product, int pence) {
            locks.writeLock().lock();                                  // waits for every reader to finish
            try {
                prices.put(product, pence);
            } finally {
                locks.writeLock().unlock();
            }
        }
    }

    public static void main(String[] args) {
        PriceList list = new PriceList();
        list.setPrice("tea", 200);
        list.setPrice("cake", 350);
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            for (int i = 0; i < 3; i++) {
                pool.submit(() -> System.out.println(list.total(List.of("tea", "cake")))); // 550, three times
            }
        }
    }
}
