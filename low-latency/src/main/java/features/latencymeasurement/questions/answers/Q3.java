package features.latencymeasurement.questions.answers;

/**
 * Q3: Warm-up: the first calls are slow.
 *
 * A Java method goes through several stages:
 * 1. CLASS LOADING and initialisation on first use (reading, verifying and linking classes): the first
 *    call can take tens or hundreds of microseconds.
 * 2. INTERPRETER: bytecode is interpreted, maybe 10-50 times slower than compiled code.
 * 3. C1 (the client compiler) compiles it quickly, with profiling, after a few hundred to a few thousand
 *    calls (or loop iterations).
 * 4. C2 (the server compiler) recompiles hot methods with full optimisation (inlining, escape analysis,
 *    loop unrolling, vectorising) after ~10,000+ calls, using the profile C1 gathered.
 * This is TIERED COMPILATION. The JIT topic goes deeper.
 *
 * What it means:
 * - A service's first requests are slow. Low-latency systems WARM UP before going live: they replay
 *   recorded or synthetic traffic through the real code paths (not a separate "warm-up" method: the JIT
 *   compiles what's actually called, with the profile it sees).
 * - Any measurement that includes the early calls measures the interpreter. JMH handles this for you
 *   with warm-up iterations; hand-written timing loops must discard the start.
 * - Warmed-up code can still DEOPTIMISE later, if a new code path or type shows up (see jit).
 *
 * Remember:
 * - Class loading -> interpreter -> C1 -> C2. Steady state only after ~10,000+ calls.
 * - Warm up with realistic traffic before going live, and never measure the cold start by accident.
 * - Options exist to reduce warm-up: CDS archives (class loading), and in newer JDKs AOT caches.
 */
public final class Q3 {

    record Order(long id, long price, int quantity) {
    }

    static long checksum;

    static long notional(Order order) {
        long total = 0;
        for (int i = 0; i < 50; i++) {
            total += order.price() * order.quantity() + (i ^ order.id());
        }
        return total;
    }

    public static void main(String[] args) {
        int calls = 20_000;
        long[] nanos = new long[calls];
        for (int i = 0; i < calls; i++) {
            Order order = new Order(i, 100 + i % 7, 1 + i % 5);
            long start = System.nanoTime();
            checksum += notional(order);
            nanos[i] = System.nanoTime() - start;
        }
        int[][] ranges = {{0, 1}, {1, 10}, {10, 100}, {100, 1_000}, {1_000, 5_000}, {5_000, 10_000}, {10_000, 20_000}};
        for (int[] range : ranges) {
            long total = 0;
            for (int i = range[0]; i < range[1]; i++) {
                total += nanos[i];
            }
            System.out.printf("calls %,6d - %,6d: %,8d ns per call on average%n", range[0] + 1, range[1], total / (range[1] - range[0]));
        }
        // calls      1 -      1:    9,600 ns   (first call: linking and initialising what it uses)
        // calls      2 -     10:    4,888 ns   (interpreted)
        // calls     11 -    100:    2,851 ns   (interpreted: the loop inside gets compiled first)
        // calls    101 -  1,000:      368 ns   (C1-compiled)
        // calls  1,001 -  5,000:      199 ns   (C1, then C2)
        // calls  5,001 - 10,000:       64 ns   (C2-compiled)
        // calls 10,001 - 20,000:       64 ns   (steady state: 75 times faster than the interpreter)
    }
}
