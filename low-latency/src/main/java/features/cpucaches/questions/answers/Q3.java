package features.cpucaches.questions.answers;

import java.util.Random;

/**
 * Q3: Working-set size: finding L1, L2, L3 and RAM.
 *
 * POINTER CHASING: next = array[next], where the array holds one random cycle through all its slots. Each
 * read depends on the one before, so the CPU can't start the next read early, or guess where it is. The
 * time per step is the pure LATENCY of wherever the data lives.
 *
 * The slots are spaced one cache line apart (16 ints), so every step touches a new line. As the array
 * grows past each cache's size, the time per read jumps:
 *   up to ~32-48 KB    ~1-2 ns    L1
 *   up to ~1-2 MB      ~3-5 ns    L2
 *   up to ~L3 size     ~10-20 ns  L3
 *   bigger             ~80+ ns    RAM (plus TLB misses: the page-table lookups for each new 4 KB page)
 * Exactly where the steps fall tells you your CPU's cache sizes.
 *
 * This is why keeping the HOT data small matters so much: a structure that fits in L2 can be 20 times
 * faster to look things up in than one that has to go to RAM.
 *
 * Remember:
 * - Dependent random reads cost the full latency of wherever the data is: ~1 ns (L1) to ~80+ ns (RAM).
 * - Keep hot working sets small: compact data, primitive arrays, no pointers between objects.
 * - Linked structures (lists, trees, hash chains with node objects) are pointer chases.
 */
public final class Q3 {

    static final int INTS_PER_LINE = 16;

    /** Builds an int[] where following array[i] visits every cache line once, in a random order. */
    static int[] randomCycle(int bytes) {
        int lines = bytes / 64;
        int[] order = new int[lines];
        for (int i = 0; i < lines; i++) {
            order[i] = i;
        }
        Random random = new Random(42);
        for (int i = lines - 1; i > 0; i--) {                  // shuffle the visiting order
            int j = random.nextInt(i + 1);
            int tmp = order[i];
            order[i] = order[j];
            order[j] = tmp;
        }
        int[] array = new int[lines * INTS_PER_LINE];
        for (int i = 0; i < lines; i++) {
            array[order[i] * INTS_PER_LINE] = order[(i + 1) % lines] * INTS_PER_LINE;
        }
        return array;
    }

    static double nanosPerRead(int[] array) {
        int steps = 20_000_000;
        int next = 0;
        for (int i = 0; i < 1_000_000; i++) {                 // warm up (and pull the data into cache)
            next = array[next];
        }
        long start = System.nanoTime();
        for (int i = 0; i < steps; i++) {
            next = array[next];
        }
        long elapsed = System.nanoTime() - start;
        if (next == -1) {
            System.out.println("never happens: stops the JIT removing the loop");
        }
        return elapsed / (double) steps;
    }

    public static void main(String[] args) {
        for (int kb = 16; kb <= 256 * 1024; kb *= 2) {
            double nanos = nanosPerRead(randomCycle(kb * 1024));
            String size = kb < 1024 ? kb + " KB" : kb / 1024 + " MB";
            System.out.printf("%7s: %6.1f ns per read  %s%n", size, nanos, "#".repeat((int) Math.min(80, Math.round(nanos))));
        }
        // Measured here (the steps show this CPU has a 32 KB L1, a 256 KB L2 and an L3 of a few MB):
        //  16 KB -  32 KB:   ~1.5 ns   L1
        //  64 KB - 256 KB:   ~3.2 ns   L2
        // 512 KB -   4 MB:   ~10-30 ns L3 (noisy: the L3 is shared with everything else running)
        //   8 MB - 256 MB:   ~50-87 ns RAM, still rising slowly as TLB misses increase
    }
}
