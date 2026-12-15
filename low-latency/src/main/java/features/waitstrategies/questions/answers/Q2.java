package features.waitstrategies.questions.answers;

import java.util.Arrays;
import java.util.concurrent.locks.LockSupport;

/**
 * Q2: How long does "park for 1 us" really take?
 *
 * parkNanos(n) and sleep(...) ask the OS to wake the thread after AT LEAST n. The OS can only wake
 * threads on its timer interrupts, and then the thread has to be scheduled again:
 * - Linux: high-resolution timers, so parkNanos(1 us) takes ~50-60 us (the default "timer slack" adds
 *   ~50 us; it can be lowered per thread). 1 ms takes ~1.06 ms.
 * - Windows: the timer ticks every 15.6 ms by default. Any program can ask for 1 ms (browsers, media
 *   players, and the JVM itself, for Thread.sleep), which then applies to the whole machine. So
 *   parkNanos(1 us) can take anything from ~0.5 ms to 15.6 ms, depending on what ELSE is running.
 * The request is a MINIMUM, never a promise. You can't wait for a few microseconds by parking or
 * sleeping: below ~50 us (Linux) or ~1 ms (Windows), only spinning works.
 *
 * Remember:
 * - parkNanos/sleep are rounded UP to the OS timer: ~50 us minimum on Linux, 1-15.6 ms on Windows.
 * - For waits shorter than that, spin (or spin, then yield).
 * - Timer behaviour on Windows depends on other programs: measure on the real production machine/OS.
 */
public final class Q2 {

    static long medianNanos(long requested, boolean sleep) throws InterruptedException {
        int samples = requested >= 1_000_000 ? 20 : 50;
        long[] actual = new long[samples];
        for (int i = 0; i < samples; i++) {
            long start = System.nanoTime();
            if (sleep) {
                Thread.sleep(requested / 1_000_000, (int) (requested % 1_000_000));
            } else {
                LockSupport.parkNanos(requested);
            }
            actual[i] = System.nanoTime() - start;
        }
        Arrays.sort(actual);
        return actual[samples / 2];
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.printf("%-12s %22s %22s%n", "requested", "parkNanos (median)", "sleep (median)");
        for (long requested : new long[] {1_000, 10_000, 100_000, 1_000_000}) {
            System.out.printf("%,9d ns %,19d ns %,19d ns%n", requested, medianNanos(requested, false), medianNanos(requested, true));
        }
        // requested        parkNanos (median)         sleep (median)      (Windows, measured here)
        //     1,000 ns          15,464,800 ns           1,911,500 ns
        //    10,000 ns          15,404,700 ns           1,093,700 ns
        //   100,000 ns          15,406,800 ns           1,136,500 ns
        // 1,000,000 ns          15,373,100 ns           1,962,400 ns
        // parkNanos waits for the 15.6 ms timer tick. Thread.sleep uses a high-resolution timer on Windows,
        // so it's ~1-2 ms. On Linux: ~55,000 ns for 1 us, ~1,060,000 ns for 1 ms, for both.
    }
}
