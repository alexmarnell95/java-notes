package features.waitstrategies.questions.answers;

import java.util.concurrent.locks.LockSupport;

/**
 * Q3: A backoff strategy: spin, then yield, then park.
 *
 * An IDLE STRATEGY separates "how to wait" from the work loop:
 *     while (running) {
 *         int workCount = doWork();          // poll queues, sockets...
 *         idle.idle(workCount);              // workCount > 0: reset the backoff; 0: back off a bit more
 *     }
 * BACKOFF combines the strategies of Q1: when work stops arriving, SPIN for a short while (work often
 * comes again within microseconds), then YIELD for a while, then PARK, doubling the park time up to a
 * maximum. As soon as there's work again, it resets to spinning.
 * Result: microsecond latency while busy, and almost no CPU when idle for long. The cost: after a long
 * quiet period, the first message waits for the current park to finish (up to the maximum, and on
 * Windows up to the timer tick: Q2).
 *
 * Agrona's BackoffIdleStrategy (the default for Aeron's agents) is exactly this, with defaults of
 * 10 spins, 5 yields, then parking from 1 us up to 1 ms.
 *
 * Remember:
 * - Idle strategy = a pluggable "how to wait", called with how much work was just done.
 * - Backoff: spin -> yield -> park with growing times; reset when there's work.
 * - Good default for most threads: low latency when busy, low CPU when quiet.
 */
public final class Q3 {

    public interface IdleStrategy {
        void idle(int workCount);
    }

    public static final class BackoffIdleStrategy implements IdleStrategy {
        private final int maxSpins;
        private final int maxYields;
        private final long minParkNanos;
        private final long maxParkNanos;
        private int spins;
        private int yields;
        private long parkNanos;

        public BackoffIdleStrategy(int maxSpins, int maxYields, long minParkNanos, long maxParkNanos) {
            this.maxSpins = maxSpins;
            this.maxYields = maxYields;
            this.minParkNanos = minParkNanos;
            this.maxParkNanos = maxParkNanos;
            reset();
        }

        @Override
        public void idle(int workCount) {
            if (workCount > 0) {
                reset();
                return;
            }
            if (spins < maxSpins) {
                spins++;
                Thread.onSpinWait();
            } else if (yields < maxYields) {
                yields++;
                Thread.yield();
            } else {
                LockSupport.parkNanos(parkNanos);
                parkNanos = Math.min(parkNanos * 2, maxParkNanos);
            }
        }

        public void reset() {
            spins = 0;
            yields = 0;
            parkNanos = minParkNanos;
        }

        /** Which phase it's in, for the demo. */
        String phase() {
            if (spins < maxSpins) {
                return "spinning (" + spins + "/" + maxSpins + ")";
            }
            if (yields < maxYields) {
                return "yielding (" + yields + "/" + maxYields + ")";
            }
            return "parking for " + parkNanos / 1_000 + " us";
        }
    }

    public static void main(String[] args) {
        BackoffIdleStrategy idle = new BackoffIdleStrategy(10, 5, 1_000, 1_000_000);
        int[] report = {0, 9, 10, 14, 15, 16, 17, 20, 25};
        int reportIndex = 0;
        for (int call = 0; call <= 25; call++) {
            if (reportIndex < report.length && report[reportIndex] == call) {
                System.out.printf("after %2d idle calls with no work: %s%n", call, idle.phase());
                reportIndex++;
            }
            idle.idle(0);
        }
        idle.idle(1);                                            // work arrived
        System.out.println("after a call with work:           " + idle.phase());
        // after  0 idle calls with no work: spinning (0/10)
        // after 10 idle calls with no work: yielding (0/5)
        // after 15 idle calls with no work: parking for 1 us
        // after 16 idle calls with no work: parking for 2 us
        // after 25 idle calls with no work: parking for 1000 us       (the maximum)
        // after a call with work:           spinning (0/10)
    }
}
