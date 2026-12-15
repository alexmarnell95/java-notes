package features.latencymeasurement.questions.answers;

import java.time.Instant;

/**
 * Q1: Clocks: currentTimeMillis, nanoTime and Instant.
 *
 * System.currentTimeMillis()   WALL-CLOCK time: milliseconds since 1970 (UTC). For timestamps that mean
 *                              a date and time (logs, records). It can JUMP: NTP corrections, the user
 *                              changing the clock, leap-second smearing.
 * Instant.now()                Wall-clock time too, as an object. Its resolution depends on the OS:
 *                              about a microsecond on Linux, much coarser on Windows. For
 *                              human-meaningful timestamps.
 * System.nanoTime()            A MONOTONIC clock: nanoseconds since an arbitrary start point. It never
 *                              jumps, so the DIFFERENCE between two readings is an elapsed time. Meaningless
 *                              as a date, and not comparable between JVMs/machines.
 *
 * Use nanoTime to time anything. With currentTimeMillis, a clock adjustment during the measurement can
 * give a negative or hugely wrong duration, and the resolution is too coarse for short operations anyway.
 *
 * RESOLUTION (the smallest step it can show) and COST both matter. nanoTime has nanosecond UNITS, but its
 * real step depends on the OS: ~10-30 ns on Linux (reading the CPU's time-stamp counter directly), 100 ns
 * on Windows (QueryPerformanceCounter ticks at 10 MHz). A call costs ~15-25 ns. So an operation shorter
 * than a few hundred nanoseconds can't be timed one call at a time: use JMH (libraries/jmh) for those.
 *
 * Remember:
 * - Durations: System.nanoTime() differences. Never currentTimeMillis (it can jump, and it's coarse).
 * - Dates and times: Instant.now() / currentTimeMillis.
 * - nanoTime costs ~20 ns and steps by 10-100 ns: don't time sub-microsecond things one call at a time.
 */
public final class Q1 {

    /** The smallest non-zero difference seen between consecutive readings (sampled for up to 200 ms). */
    static long smallestStep(java.util.function.LongSupplier clock) {
        long smallest = Long.MAX_VALUE;
        long stopAt = System.nanoTime() + 200_000_000L;
        for (int i = 0; i < 1_000_000 && System.nanoTime() < stopAt; i++) {
            long a = clock.getAsLong();
            long b;
            do {
                b = clock.getAsLong();
            } while (b == a);
            smallest = Math.min(smallest, b - a);
        }
        return smallest;
    }

    static double nanosPerCall(java.util.function.LongSupplier clock) {
        long sink = 0;
        int calls = 10_000_000;
        long start = System.nanoTime();
        for (int i = 0; i < calls; i++) {
            sink += clock.getAsLong();
        }
        long elapsed = System.nanoTime() - start;
        if (sink == 42) {
            System.out.println();
        }
        return elapsed / (double) calls;
    }

    public static void main(String[] args) {
        System.out.printf("nanoTime:          smallest step %,8d ns   cost %5.1f ns per call%n",
                smallestStep(System::nanoTime), nanosPerCall(System::nanoTime));
        System.out.printf("currentTimeMillis: smallest step %,8d ns   cost %5.1f ns per call%n",
                smallestStep(System::currentTimeMillis) * 1_000_000, nanosPerCall(System::currentTimeMillis));
        java.util.function.LongSupplier instantNanos = () -> {
            Instant now = Instant.now();
            return now.getEpochSecond() * 1_000_000_000L + now.getNano();
        };
        System.out.printf("Instant.now():     smallest step %,8d ns   cost %5.1f ns per call%n",
                smallestStep(instantNanos), nanosPerCall(instantNanos));
        // nanoTime:          smallest step      100 ns   cost ~23-27 ns per call   (Windows; ~20-30 ns steps on Linux)
        // currentTimeMillis: smallest step 1,000,000 ns   cost ~5 ns per call
        // Instant.now():     smallest step ~164,000 ns   cost ~20 ns per call      (Windows, here; ~1 us on Linux)
    }
}
