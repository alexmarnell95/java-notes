package features.threading.questions.answers;

/**
 * Q6: volatile.
 *
 * Without volatile, the JIT compiler may decide `running` never changes inside the loop, since nothing
 * in the loop writes it, and keep it in a register. The worker then never sees the update and loops
 * forever. volatile guarantees every read sees the latest write by any thread (VISIBILITY), and stops
 * that optimisation.
 *
 * volatile does NOT make count++ atomic. It's still read-add-write, and two threads can still read the
 * same value. volatile gives visibility, not mutual exclusion.
 *
 * Remember:
 * - volatile = visibility (and ordering), but NO atomicity for compound actions.
 * - Use it for simple flags and for values written by ONE thread and read by others.
 * - For counters, use AtomicInteger/AtomicLong/LongAdder (concurrency) or synchronized.
 * - Accessing a volatile has a cost, but much less than a lock.
 */
public final class Q6 {

    static volatile boolean running = true;

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            long spins = 0;
            while (running) {            // re-reads running every time, because it's volatile
                spins++;
            }
            System.out.println("worker saw running=false after " + spins + " spins");
        });
        worker.start();
        Thread.sleep(100);
        running = false;                 // visible to the worker straight away
        worker.join(1_000);
        System.out.println("worker stopped: " + !worker.isAlive());
    }
}
