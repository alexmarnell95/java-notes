package features.waitstrategies.questions.answers;

/**
 * Q1: Four ways to wait: spin, yield, park, sleep.
 *
 * A thread waiting for work has four basic choices:
 * - BUSY-SPIN: check, check, check... with Thread.onSpinWait() in the loop. Reacts in tens of
 *   nanoseconds, but uses 100% of a core FOREVER, even when there's nothing to do.
 * - YIELD: Thread.yield() between checks: lets the OS run another thread on this core if one is waiting.
 *   With idle cores it's almost as fast as spinning (and still uses ~100% CPU, mostly in the kernel).
 * - PARK/UNPARK (BLOCKING): LockSupport.park() puts the thread to sleep until another thread calls
 *   unpark(it). Uses no CPU while waiting, but waking a parked thread goes through the OS scheduler:
 *   ~5-50 us. This is what locks, BlockingQueue, CompletableFuture.get() do underneath.
 * - SLEEP: Thread.sleep(1) between checks. No CPU, no signalling needed, but up to a whole sleep period
 *   late (and see Q2 for how long "1 ms" really is).
 *
 * Thread.onSpinWait() (Java 9+) compiles to the x86 PAUSE instruction (ARM: YIELD/ISB). It tells the CPU
 * "this is a spin loop": it slows the loop slightly (saving power), lets the other hyperthread on the
 * same core run faster, and avoids a pipeline flush when the awaited value finally changes. Always put it
 * in spin loops.
 *
 * Remember:
 * - Spin: lowest latency (~100s of ns round trip), 100% of a core. Park/unpark: no CPU, ~10-50 us wake-up.
 * - Sleep: no CPU and no signalling, but latency of up to the sleep period (or the OS timer tick).
 * - Use Thread.onSpinWait() in every spin loop.
 */
public final class Q1 {

    public static void main(String[] args) throws InterruptedException {
        PingPong.run(PingPong.BUSY_SPIN, 50_000, 0);                     // warm up the code paths
        System.out.println("busy-spin:     " + PingPong.run(PingPong.BUSY_SPIN, 100_000, 0));
        System.out.println("yield:         " + PingPong.run(PingPong.YIELD, 100_000, 0));
        System.out.println("park/unpark:   " + PingPong.run(PingPong.BLOCKING, 20_000, 0));
        System.out.println("sleep(1):      " + PingPong.run(PingPong.SLEEP_1MS, 100, 0));
        // busy-spin:     round trip p50       100 ns   p99       200 ns   responder CPU  92%
        // yield:         round trip p50       600 ns   p99       700 ns   responder CPU  95%
        // park/unpark:   round trip p50     2,100 ns   p99     6,000 ns   responder CPU  67%
        // sleep(1):      round trip p50 1,914,400 ns   p99 2,142,500 ns   responder CPU   0%
        // (park/unpark is fast here only because pings come back to back: the responder is often still
        //  awake when the next one arrives. Q5 shows the real wake-up cost: ~40 us.)
    }
}
