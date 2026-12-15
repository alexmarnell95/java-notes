package features.waitstrategies.questions.answers;

/**
 * Q4: Threads and cores: when spinning goes wrong.
 *
 * A busy-spinning thread only works if it has a CPU core to itself. With MORE runnable threads than
 * cores, the OS time-slices them: a spinning thread can be descheduled for a whole time slice (several
 * ms), and while it's off the CPU it can't see its message, however fast it would have reacted. Worse,
 * spinning threads waste the slices other threads need.
 *
 * Here: the busy-spin ping-pong alone (2 spinning threads), then alongside `cores` extra threads that
 * spin forever, so there are more busy threads than cores. The median barely changes, but the tail
 * explodes into milliseconds.
 *
 * In production low-latency systems:
 * - Count threads: the number of busy-spinning threads must be well below the number of cores. Everything
 *   else (GC, logging, monitoring, JIT compiler threads, the OS) needs cores too.
 * - THREAD AFFINITY (pinning): bind each critical thread to one core, so the OS never moves it (moving
 *   loses the warm L1/L2 caches). Java has no API for this: use OpenHFT's Java-Thread-Affinity library,
 *   or start the JVM under `taskset` (Linux) / `start /affinity` (Windows).
 * - CORE ISOLATION (Linux: isolcpus, nohz_full, IRQ affinity): keep the OS and interrupts off those cores
 *   entirely, so the pinned thread is never interrupted.
 * - Disable hyperthreading on those cores, or leave the sibling hyperthread idle: the two share a core.
 *
 * Remember:
 * - Spinning threads need dedicated cores. Busy threads > cores = millisecond stalls.
 * - Pin critical threads (affinity library / taskset) and isolate their cores (isolcpus) on Linux.
 * - Budget cores for everything else too: GC, JIT, logging, the OS.
 */
public final class Q4 {

    public static void main(String[] args) throws InterruptedException {
        int cores = Runtime.getRuntime().availableProcessors();
        PingPong.run(PingPong.BUSY_SPIN, 50_000, 0);                            // warm up
        System.out.println("CPU cores: " + cores);
        System.out.println("ping-pong alone:                  " + PingPong.run(PingPong.BUSY_SPIN, 200_000, 0));

        Thread[] hogs = new Thread[cores];
        for (int i = 0; i < cores; i++) {
            hogs[i] = new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.onSpinWait();
                }
            });
            hogs[i].setDaemon(true);
            hogs[i].start();
        }
        System.out.println("with " + cores + " extra spinning threads:     " + PingPong.run(PingPong.BUSY_SPIN, 200_000, 0));
        for (Thread hog : hogs) {
            hog.interrupt();
        }
        // CPU cores: 6
        // ping-pong alone:                  round trip p50 100 ns   p99 200 ns   max     93,600 ns   responder CPU 98%
        // with 6 extra spinning threads:     round trip p50 100 ns   p99 200 ns   max 34,881,500 ns   responder CPU 53%
        // (35 ms: the responder was descheduled for whole time slices)
    }
}
