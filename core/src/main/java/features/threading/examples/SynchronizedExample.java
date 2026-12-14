package features.threading.examples;

/**
 * synchronized: only one thread at a time runs code guarded by the same lock.
 */
public final class SynchronizedExample {

    static final class Counter {
        private final Object lock = new Object();
        private int value;

        void increment() {
            synchronized (lock) {              // block form, with a private lock
                value++;
            }
        }

        int get() {
            synchronized (lock) {              // reads must use the same lock as writes
                return value;
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();
        Runnable work = () -> {
            for (int i = 0; i < 50_000; i++) {
                counter.increment();
            }
        };
        Thread a = new Thread(work);
        Thread b = new Thread(work);
        a.start();
        b.start();
        a.join();
        b.join();
        System.out.println(counter.get()); // 100000
    }
}
