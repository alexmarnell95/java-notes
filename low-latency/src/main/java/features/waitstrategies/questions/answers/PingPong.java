package features.waitstrategies.questions.answers;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import java.util.concurrent.locks.LockSupport;

/**
 * Shared by the answers: a sender and a responder thread passing a counter back and forth through two
 * volatile fields (single writer each, memory model Q2). The SENDER always busy-spins, so the round-trip
 * time measures how quickly the RESPONDER notices each ping with its wait strategy.
 */
public final class PingPong {

    /** How the responder waits. idle(0) is called each time it checks and finds nothing. */
    public interface Waiter {
        void idle(int workCount);

        default boolean needsUnpark() {
            return false;
        }

        default void reset() {
        }
    }

    public static final Waiter BUSY_SPIN = workCount -> Thread.onSpinWait();
    public static final Waiter YIELD = workCount -> Thread.yield();
    public static final Waiter SLEEP_1MS = workCount -> {
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    };
    /** park() until the sender calls unpark(): like a lock/condition, or the Disruptor's BlockingWaitStrategy. */
    public static final Waiter BLOCKING = new Waiter() {
        public void idle(int workCount) {
            LockSupport.park();
        }

        public boolean needsUnpark() {
            return true;
        }
    };

    private volatile long ping;
    private volatile long pong;
    private volatile boolean running = true;

    /** Result of a run: round-trip percentiles in ns, and the responder's CPU use (100 = one whole core). */
    public record Result(long p50, long p99, long max, double cpuPercent) {
        @Override
        public String toString() {
            return String.format("round trip p50 %,9d ns   p99 %,11d ns   max %,11d ns   responder CPU %3.0f%%", p50, p99, max, cpuPercent);
        }
    }

    /**
     * Sends `count` pings and waits for each pong. gapNanos = 0 sends back to back; otherwise it waits
     * gapNanos of quiet after each pong before sending the next ping.
     */
    public static Result run(Waiter waiter, int count, long gapNanos) throws InterruptedException {
        PingPong pp = new PingPong();
        ThreadMXBean threads = ManagementFactory.getThreadMXBean();
        long[] cpu = new long[2];
        Thread responder = new Thread(() -> {
            cpu[0] = threads.getCurrentThreadCpuTime();
            long seen = 0;
            while (pp.running) {
                long value = pp.ping;
                if (value != seen) {
                    seen = value;
                    pp.pong = value;                      // answer
                    waiter.reset();
                } else {
                    waiter.idle(0);
                }
            }
            cpu[1] = threads.getCurrentThreadCpuTime();
        });
        responder.setDaemon(true);
        responder.start();

        long[] rtt = new long[count];
        long wallStart = System.nanoTime();
        for (int i = 0; i < count; i++) {
            if (gapNanos > 0) {
                long next = System.nanoTime() + gapNanos;
                while (System.nanoTime() < next) {
                    Thread.onSpinWait();
                }
            }
            long value = i + 1;
            long start = System.nanoTime();
            pp.ping = value;
            if (waiter.needsUnpark()) {
                LockSupport.unpark(responder);
            }
            while (pp.pong != value) {
                Thread.onSpinWait();
            }
            rtt[i] = System.nanoTime() - start;
        }
        long wallNanos = System.nanoTime() - wallStart;
        pp.running = false;
        LockSupport.unpark(responder);
        responder.join();
        Arrays.sort(rtt);
        double cpuPercent = 100.0 * (cpu[1] - cpu[0]) / wallNanos;
        return new Result(rtt[count / 2], rtt[(int) (count * 0.99)], rtt[count - 1], cpuPercent);
    }

    private PingPong() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("PingPong is a helper for Q1, Q4 and Q5. A quick busy-spin run:");
        System.out.println(run(BUSY_SPIN, 100_000, 0));
    }
}
