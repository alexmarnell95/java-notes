package features.threading.questions.answers;

/**
 * Q4: A race condition.
 *
 * count++ looks like one step, but it's THREE: read count, add 1, write it back. If two threads read the
 * same value (say 41) before either writes, both write 42 and one increment is LOST. This is a race
 * condition: the result depends on the timing of the threads.
 *
 * Remember:
 * - Read-modify-write operations (x++, x += n, "check then act" such as if (!map.containsKey(k)) map.put(k, v))
 *   are NOT atomic.
 * - Race conditions are intermittent. Code can pass tests a hundred times and fail in production. "It
 *   works on my machine" proves nothing.
 * - Fixes: synchronized (Q5), AtomicInteger/LongAdder (concurrency), or not sharing mutable state at all.
 */
public final class Q4 {

    static int count = 0;

    public static void main(String[] args) throws InterruptedException {
        Runnable increment = () -> {
            for (int i = 0; i < 100_000; i++) {
                count++;
            }
        };
        Thread a = new Thread(increment);
        Thread b = new Thread(increment);
        a.start();
        b.start();
        a.join();
        b.join();
        System.out.println("expected 200000, got " + count);
    }
}
