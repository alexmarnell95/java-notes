package features.waitstrategies.questions.answers;

/**
 * Q5: Putting it together: latency vs CPU at a low message rate.
 *
 * Q1 sent pings BACK TO BACK, so the responder was never idle for long. Real systems are often quiet:
 * here, each ping is sent 1 ms after the previous answer. Now the waiting strategy matters much more:
 * - BUSY-SPIN is always ready: lowest latency, but 100% of a core for 0.1% useful work.
 * - BACKOFF (Q3) has backed off to parking by the time each ping arrives, so most pings wait for the
 *   current park to end: latency up to the max park time (or the Windows timer tick), CPU low.
 * - BLOCKING (park/unpark) wakes when signalled: ~10-50 us of OS wake-up per message, almost no CPU,
 *   and the SENDER pays for the unpark call.
 *
 * Picking one per thread:
 * - Trading engine / market-data main loop: BUSY-SPIN on a dedicated, pinned core (Q4). Every
 *   microsecond counts and the core is reserved anyway.
 * - Logging / persistence / I/O threads: BACKOFF or BLOCKING. They must keep up, but a few hundred
 *   microseconds don't matter, and they shouldn't burn cores.
 * - Monitoring, housekeeping: BLOCKING or SLEEP. Latency is irrelevant.
 * - Not enough cores to dedicate one? Then don't busy-spin at all: backoff is the safe default.
 *
 * Remember:
 * - At low message rates, only spinning gives consistently low latency, and it costs a whole core.
 * - Backoff = good latency when busy, poor latency after idle periods, low CPU.
 * - Choose per thread: spin for the critical path on reserved cores, backoff/blocking for the rest.
 */
public final class Q5 {

    public static void main(String[] args) throws InterruptedException {
        Q3.BackoffIdleStrategy backoffState = new Q3.BackoffIdleStrategy(100, 10, 1_000, 1_000_000);
        PingPong.Waiter backoff = new PingPong.Waiter() {
            public void idle(int workCount) {
                backoffState.idle(workCount);
            }

            public void reset() {
                backoffState.reset();
            }
        };
        int count = 1_000;
        long gap = 1_000_000;
        PingPong.run(PingPong.BUSY_SPIN, 50_000, 0);               // warm up
        System.out.println("each ping sent 1 ms after the previous answer:");
        System.out.println("  busy-spin: " + PingPong.run(PingPong.BUSY_SPIN, count, gap));
        System.out.println("  backoff:   " + PingPong.run(backoff, count, gap));
        System.out.println("  blocking:  " + PingPong.run(PingPong.BLOCKING, count, gap));
        // busy-spin: round trip p50        200 ns   p99        200 ns   responder CPU 100%
        // backoff:   round trip p50 14,376,800 ns   p99 15,156,500 ns   responder CPU   0%   (parked when each ping
        //            arrives: on Windows a park lasts a 15.6 ms timer tick; on Linux it would be ~1 ms here)
        // blocking:  round trip p50     39,500 ns   p99     54,900 ns   responder CPU   0%
    }
}
