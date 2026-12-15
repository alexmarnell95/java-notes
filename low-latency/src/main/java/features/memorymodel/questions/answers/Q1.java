package features.memorymodel.questions.answers;

/**
 * Q1: Visibility: the loop that never stops.
 *
 * Without synchronisation, Java gives NO guarantee that a write by one thread is ever seen by another.
 * In practice: the JIT compiles the worker's loop, sees that nothing IN THE LOOP changes running, and
 * HOISTS the read out of it:   if (running) { while (true) { n++; } }
 * That's a legal optimisation for single-threaded code, and the JMM allows it here. So the worker spins
 * forever, even though main set running = false long ago. (CPU caches aren't the culprit on x86: they're
 * kept coherent. The compiler is.)
 *
 * volatile fixes it: every read of a volatile field must actually read memory (it can't be hoisted or
 * cached in a register), and a volatile write becomes visible to later volatile reads.
 *
 * Remember:
 * - Plain fields shared between threads with no synchronisation: other threads may NEVER see updates.
 * - volatile (or a lock, or an Atomic*) for flags that another thread reads.
 * - The bug may only appear once the JIT has compiled the loop: in tests that run briefly, it can hide.
 */
public final class Q1 {

    static boolean plainRunning = true;
    static volatile boolean volatileRunning = true;

    public static void main(String[] args) throws InterruptedException {
        Thread plain = new Thread(() -> {
            long n = 0;
            while (plainRunning) {
                n++;
            }
            System.out.println("plain worker stopped after " + n + " iterations");
        });
        plain.setDaemon(true);                       // so the program can still exit if it never stops
        plain.start();
        Thread.sleep(100);                           // long enough for the JIT to compile the loop
        plainRunning = false;
        plain.join(1_000);
        System.out.println("plain flag: worker still running 1 s after the flag was cleared? " + plain.isAlive());

        Thread withVolatile = new Thread(() -> {
            long n = 0;
            while (volatileRunning) {
                n++;
            }
            System.out.println("volatile worker stopped after " + n + " iterations");
        });
        withVolatile.start();
        Thread.sleep(100);
        volatileRunning = false;
        withVolatile.join(1_000);
        System.out.println("volatile flag: worker still running? " + withVolatile.isAlive());
        // plain flag: worker still running 1 s after the flag was cleared? true   (it never stops)
        // volatile worker stopped after ... iterations
        // volatile flag: worker still running? false
    }
}
