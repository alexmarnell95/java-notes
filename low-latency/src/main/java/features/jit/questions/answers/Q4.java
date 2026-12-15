package features.jit.questions.answers;

import java.util.List;
import support.Jvm;

/**
 * Q4: Escape analysis: allocations that disappear.
 *
 * ESCAPE ANALYSIS: the JIT checks whether an object can be seen outside the method (stored in a field or
 * array, returned, passed to a method that isn't inlined, or used for synchronisation by others). If it
 * can't ESCAPE, C2 doesn't need a real object at all: SCALAR REPLACEMENT turns its fields into local
 * variables (registers). No allocation, no GC work, and often the whole computation collapses.
 *
 * Here distance() creates a new Point on every call. With escape analysis (on by default), the hot loop
 * allocates NOTHING. With -XX:-DoEscapeAnalysis it allocates two 32-byte Points per call
 * (12-byte header + two doubles, rounded up): 64 MB for a million calls.
 *
 * What stops it:
 * - the object escapes (stored in a field, a collection, returned to a caller that isn't inlined)
 * - the method that receives it isn't inlined (too big, megamorphic: Q2, Q3), so the JIT can't see what
 *   happens to it
 * - it's created on only SOME paths, and merged with another object later (C2 handles this less well)
 * - large arrays, or arrays with a size that isn't a constant
 * It only happens in C2-compiled code: during warm-up, every allocation is real.
 *
 * Remember:
 * - Short-lived objects that never leave a (fully inlined) method can cost nothing: scalar replacement.
 * - It's fragile: an escape, or a call that isn't inlined, brings the allocation back. Measure it.
 * - Garbage-free code shouldn't RELY on it for anything critical (see garbagefree).
 */
public final class Q4 {

    record Point(double x, double y) {
        double distanceTo(Point other) {
            double dx = x - other.x;
            double dy = y - other.y;
            return Math.sqrt(dx * dx + dy * dy);
        }
    }

    static double distance(double x1, double y1, double x2, double y2) {
        Point a = new Point(x1, y1);              // two allocations per call... in the source code
        Point b = new Point(x2, y2);
        return a.distanceTo(b);
    }

    static double run(int calls) {
        double total = 0;
        for (int i = 0; i < calls; i++) {
            total += distance(i, i + 1, i + 2, i + 3);
        }
        return total;
    }

    public static void main(String[] args) {
        if (args.length > 0) {                                  // the child JVM
            for (int i = 0; i < 20; i++) {
                run(1_000_000);                                 // warm up until C2 has compiled run()
            }
            long before = Jvm.allocatedBytes();
            double result = run(1_000_000);
            long after = Jvm.allocatedBytes();
            System.out.printf("%,d bytes allocated by 1,000,000 calls (%.0f bytes per call), result %.0f%n",
                    after - before, (after - before) / 1_000_000.0, result);
            return;
        }
        System.out.println("escape analysis on (default): " + lastLine(List.of()));
        System.out.println("-XX:-DoEscapeAnalysis:        " + lastLine(List.of("-XX:-DoEscapeAnalysis")));
        // escape analysis on (default): 0 bytes allocated by 1,000,000 calls (0 bytes per call)
        // -XX:-DoEscapeAnalysis:        64,000,000 bytes allocated by 1,000,000 calls (64 bytes per call)
    }

    static String lastLine(List<String> flags) {
        List<String> output = Jvm.runAndCapture(Q4.class, flags, "child");
        return output.get(output.size() - 1);
    }
}
