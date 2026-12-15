package agrona.questions.answers;

import org.agrona.concurrent.Agent;
import org.agrona.concurrent.AgentRunner;
import org.agrona.concurrent.BackoffIdleStrategy;
import org.agrona.concurrent.BusySpinIdleStrategy;
import org.agrona.concurrent.IdleStrategy;
import org.agrona.concurrent.OneToOneConcurrentArrayQueue;
import org.agrona.concurrent.SleepingMillisIdleStrategy;
import org.agrona.concurrent.YieldingIdleStrategy;
import support.JvmFlags;

/**
 * Q6: Idle strategies and Agents.
 *
 * AGENT: a unit of work with a doWork() method that does a little work and returns how much it did
 * (0 = nothing to do), plus roleName(), onStart() and onClose(). It never blocks.
 * AGENTRUNNER: runs an agent on its own thread in a loop:
 *     while (running) { int work = agent.doWork(); idleStrategy.idle(work); }
 * close() stops the loop, waits for the thread, and calls onClose(). Errors go to the error handler,
 * and the loop keeps going. This "duty cycle" design is used throughout Aeron.
 *
 * IDLE STRATEGY: what to do when doWork() found nothing. idle(0) waits a bit, and idle(n > 0) resets.
 *   BusySpinIdleStrategy        spins (Thread.onSpinWait). Lowest latency, 100% of a core, always.
 *   NoOpIdleStrategy            doesn't even spin-wait. Same, but harder on the CPU's siblings.
 *   YieldingIdleStrategy        Thread.yield(): lets other threads run. Still ~100% CPU if nothing else wants it.
 *   BackoffIdleStrategy         spins, then yields, then parks for longer and longer. A good default.
 *   SleepingMillisIdleStrategy  sleeps a fixed time. Nearly no CPU, but adds up to that delay.
 * The trade-off is always the same: the faster it notices new work, the more CPU it burns while waiting.
 *
 * The demo measures, for each strategy, the delay between offering a message to a queue and the agent
 * seeing it, after the agent has been idle for a while.
 *
 * Remember:
 * - Agent.doWork() returns the work count, and must never block.
 * - Busy spin for the lowest latency (on a dedicated core). Backoff when CPU matters. Sleeping for
 *   background tasks.
 * - Use AgentRunner.startOnThread(runner), and runner.close() to stop it cleanly.
 * - Sleeping and parking are only as precise as the OS timer: coarse and unpredictable on Windows.
 */
public final class Q6 {

    static final class TimestampAgent implements Agent {
        private final OneToOneConcurrentArrayQueue<Long> queue = new OneToOneConcurrentArrayQueue<>(16);
        private volatile long lastDelayNanos = -1;

        @Override
        public int doWork() {
            Long sentAt = queue.poll();
            if (sentAt == null) {
                return 0;                                  // nothing to do: the idle strategy decides how to wait
            }
            lastDelayNanos = System.nanoTime() - sentAt;
            return 1;
        }

        @Override
        public String roleName() {
            return "timestamp-agent";
        }

        @Override
        public void onClose() {
            System.out.print("  [" + roleName() + " closed]");
        }
    }

    static long roundTrip(TimestampAgent agent) {
        agent.lastDelayNanos = -1;
        agent.queue.offer(System.nanoTime());
        while (agent.lastDelayNanos < 0) {
            Thread.onSpinWait();
        }
        return agent.lastDelayNanos;
    }

    static long medianDelayNanos(IdleStrategy idle) throws InterruptedException {
        TimestampAgent agent = new TimestampAgent();
        AgentRunner runner = new AgentRunner(idle, Throwable::printStackTrace, null, agent);
        AgentRunner.startOnThread(runner);
        for (int i = 0; i < 20_000; i++) {
            roundTrip(agent);                              // warm-up, so this code is JIT-compiled (jmh Q1)
        }
        long[] delays = new long[15];
        for (int i = 0; i < delays.length; i++) {
            Thread.sleep(20);                              // let the agent go idle
            delays[i] = roundTrip(agent);
        }
        runner.close();
        java.util.Arrays.sort(delays);
        return delays[delays.length / 2];
    }

    public static void main(String[] args) throws InterruptedException {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q6.class, args)) {
            return;
        }

        IdleStrategy[] strategies = {
                new BusySpinIdleStrategy(),
                new YieldingIdleStrategy(),
                new BackoffIdleStrategy(),                  // default: spins, yields, then parks 1 µs .. 1 ms
                new SleepingMillisIdleStrategy(5),
        };
        for (IdleStrategy idle : strategies) {
            long nanos = medianDelayNanos(idle);
            System.out.printf("%n%-28s median delay to notice new work: %,10d ns%n", idle.getClass().getSimpleName(), nanos);
        }
        // BusySpinIdleStrategy        ~ 600 ns
        // YieldingIdleStrategy        ~ 700-2,000 ns
        // BackoffIdleStrategy         ~ 20,000 ns, or 15,000,000 ns on some runs (see below)
        // SleepingMillisIdleStrategy  ~ 3,000,000 ns (sleeping 5 ms, so on average halfway through)
        //
        // Windows quirk: a requested 1 ms park or sleep really lasts until the next tick of the system
        // timer, which is 15.6 ms by default, but 1 ms while some other program (a browser, a video player)
        // has asked for a faster timer. So the parking strategies vary wildly from run to run. Linux is far
        // more precise, which is one reason low-latency systems run on Linux.
    }
}
