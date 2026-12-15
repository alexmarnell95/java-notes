package features.falsesharing.examples;

/**
 * Per-thread slots in a shared array, spaced 128 bytes apart so each thread has its own cache lines.
 */
public final class StridedArrayExample {

    static final int STRIDE = 16;                         // 16 longs = 128 bytes

    public static void main(String[] args) throws InterruptedException {
        int threads = 4;
        long[] counts = new long[(threads + 1) * STRIDE];   // + 1: slot 0 shares a line with the array header
        Thread[] workers = new Thread[threads];
        for (int t = 0; t < threads; t++) {
            int slot = (t + 1) * STRIDE;                  // not t: that would put all four in one line
            workers[t] = Thread.ofPlatform().start(() -> {
                for (int i = 0; i < 1_000_000; i++) {
                    counts[slot]++;
                }
            });
        }
        long total = 0;
        for (int t = 0; t < threads; t++) {
            workers[t].join();
            total += counts[(t + 1) * STRIDE];
        }
        System.out.println(total);                        // 4000000
    }
}
