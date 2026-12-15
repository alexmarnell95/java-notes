package features.cpucaches.questions.answers;

/**
 * Q1: The memory hierarchy and cache lines.
 *
 * The CPU can't wait ~100 cycles for main memory on every read, so each core has small, fast caches:
 *   L1   ~32-48 KB per core          ~1 ns   (4-5 cycles)
 *   L2   ~256 KB-2 MB per core       ~3-5 ns
 *   L3   ~8-64 MB shared by cores    ~10-20 ns
 *   RAM  gigabytes                   ~60-100 ns
 * (Exact sizes depend on your CPU. Q3 measures them.)
 *
 * Data moves between memory and the caches in CACHE LINES of 64 bytes, never single bytes. Reading one
 * int loads the 15 ints next to it too. So the cost of scanning memory is set by how many LINES you
 * touch, not how many values. Summing every 16th int (one per line) touches the same lines as summing
 * every 4th, and takes nearly as long, even though it does a quarter of the additions. (Summing EVERY
 * int is slower again, because then the additions themselves start to cost more than the memory.)
 *
 * That's the basis of "mechanical sympathy": write code that uses every byte of each line it loads
 * (Q2, Q6), reads memory in an order the hardware can predict (Q4), and keeps the hot data small enough
 * to stay in cache (Q3).
 *
 * Remember:
 * - L1 ~1 ns, L2 ~4 ns, L3 ~15 ns, RAM ~80 ns. A cache miss to RAM costs about as much as hundreds of
 *   simple instructions.
 * - A cache line is 64 bytes: memory is fetched a line at a time.
 * - For memory-bound loops, cost ~ the number of cache lines touched.
 */
public final class Q1 {

    static final int[] DATA = new int[64 * 1024 * 1024];      // 256 MB: far bigger than any cache

    static long sum(int step) {
        long total = 0;
        for (int i = 0; i < DATA.length; i += step) {
            total += DATA[i];
        }
        return total;
    }

    static long bestMillis(int step) {
        long best = Long.MAX_VALUE;
        for (int run = 0; run < 5; run++) {
            long start = System.nanoTime();
            sum(step);
            best = Math.min(best, System.nanoTime() - start);
        }
        return best / 1_000_000;
    }

    public static void main(String[] args) {
        java.util.Arrays.fill(DATA, 1);
        for (int step : new int[] {1, 2, 4, 8, 16, 32, 64}) {
            System.out.printf("every %2dth int (%,11d additions): %3d ms%n", step, DATA.length / step, bestMillis(step));
        }
        // every  1th int ( 67,108,864 additions):  57 ms   here the additions themselves are part of the cost
        // every  4th int ( 16,777,216 additions):  19 ms
        // every  8th int (  8,388,608 additions):  15 ms   from 4 to 16: a quarter of the additions, almost the
        // every 16th int (  4,194,304 additions):  14 ms   same time, because every cache line is still loaded
        // every 32th int (  2,097,152 additions):  11 ms   from here whole lines are skipped, and the time drops
        // every 64th int (  1,048,576 additions):   7 ms
    }
}
