package features.garbagefree.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import support.Jvm;

/**
 * Q1: Why garbage-free, and where hidden allocations come from.
 *
 * Every allocated object must eventually be found and reclaimed by the GC. Even with modern collectors:
 * - Young collections still PAUSE the application (G1: a few ms, more with lots of live data), and the more
 *   you allocate, the more often they happen (latencymeasurement Q4).
 * - Allocation itself is cheap (a pointer bump), but new memory isn't in the CPU cache: fresh objects
 *   cause cache misses, and pollute the cache for everything else (cpucaches).
 * - Concurrent collectors (ZGC, Shenandoah) have tiny pauses, but use CPU and need headroom, and can
 *   stall allocating threads if they fall behind (gctuning).
 * So low-latency systems aim for ZERO allocation on the hot path after warm-up. Then the GC has nothing
 * to do: no pauses at all during the trading day. (Allocating at start-up is fine.)
 *
 * Hidden allocations (bytes per call, measured below):
 * - string concatenation: a new String (and byte[])
 * - autoboxing: Integer.valueOf for values outside -128..127
 * - for-each over an ArrayList: an Iterator... usually REMOVED by escape analysis (jit Q4), so 0 here
 * - a lambda that CAPTURES a variable: a new object each time (non-capturing lambdas are cached)
 * - varargs: a new array for the arguments
 * - String.format: many objects (a Formatter, a StringBuilder, the boxed arguments, the result)
 * Others: Optional, streams, Iterator on a HashMap, enum values() (copies the array), exceptions
 * (the stack trace), and logging that builds message strings.
 *
 * Remember:
 * - Allocation -> GC -> pauses and cache misses. Low-latency hot paths allocate nothing after warm-up.
 * - Usual suspects: Strings, boxing, capturing lambdas, varargs, String.format, streams, values().
 * - Escape analysis removes SOME allocations (like iterators), but don't rely on it: measure.
 */
public final class Q1 {

    static int sink;

    static int varargs(int... values) {
        return values.length;
    }

    static long bytesPerCall(IntSupplier code) {
        for (int i = 0; i < 200_000; i++) {                   // warm up: let C2 compile it
            sink += code.getAsInt();
        }
        int calls = 100_000;
        long before = Jvm.allocatedBytes();
        for (int i = 0; i < calls; i++) {
            sink += code.getAsInt();
        }
        return (Jvm.allocatedBytes() - before) / calls;
    }

    public static void main(String[] args) {
        int[] counter = {1_000};
        List<Integer> list = new ArrayList<>(List.of(1, 2, 3, 4, 5));

        System.out.printf("%-38s %4d bytes per call%n", "int arithmetic", bytesPerCall(() -> counter[0]++ * 2));
        System.out.printf("%-38s %4d bytes per call%n", "\"order \" + id", bytesPerCall(() -> ("order " + counter[0]++).length()));
        System.out.printf("%-38s %4d bytes per call%n", "Integer boxed = id (id > 127)", bytesPerCall(() -> {
            Integer boxed = counter[0]++;
            return System.identityHashCode(boxed);       // stops the JIT removing the box
        }));
        System.out.printf("%-38s %4d bytes per call%n", "for (Integer x : arrayList)", bytesPerCall(() -> {
            int total = 0;
            for (Integer x : list) {
                total += x;
            }
            return total;
        }));
        System.out.printf("%-38s %4d bytes per call%n", "capturing lambda stored in a field", bytesPerCall(() -> {
            int captured = counter[0]++;
            lastTask = () -> captured;                    // a new lambda object for each captured value
            return captured;
        }));
        System.out.printf("%-38s %4d bytes per call%n", "varargs(a, b, c)", bytesPerCall(() -> varargs(counter[0]++, 2, 3)));
        System.out.printf("%-38s %4d bytes per call%n", "String.format(\"%d @ %d\", qty, px)",
                bytesPerCall(() -> String.format("%d @ %d", counter[0]++, 7_215).length()));
        // int arithmetic                            0 bytes per call
        // "order " + id                            32 bytes per call
        // Integer boxed = id (id > 127)            16 bytes per call
        // for (Integer x : arrayList)               0 bytes per call   (escape analysis removed the iterator)
        // capturing lambda stored in a field       16 bytes per call
        // varargs(a, b, c)                          0 bytes per call   (removed too: the array never escapes)
        // String.format("%d @ %d", qty, px)       520 bytes per call
    }

    static IntSupplier lastTask;
}
