package features.streams.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Q9: Parallel streams.
 *
 * .parallel() splits the work across the common ForkJoinPool's threads. The bug: forEach(list::add)
 * makes several threads call ArrayList.add at the same time. ArrayList isn't thread-safe, so elements are
 * lost, or an exception is thrown. The fix is to let the stream build the result itself, with
 * collect/toList/reduce, which combine per-thread results safely.
 *
 * Remember:
 * - In a stream (and ESPECIALLY a parallel one), never modify shared state from a lambda. Use collect or
 *   reduce instead.
 * - Parallel streams help only with: LOTS of data (roughly 10,000+ elements), CPU-heavy work per
 *   element, a source that splits well (arrays, ArrayList, IntStream.range; not LinkedList or I/O), and
 *   no blocking.
 * - They all share the common ForkJoinPool, so one slow parallel stream can slow down others across the
 *   whole application. Measure before using them.
 */
public final class Q9 {

    public static void main(String[] args) {
        long start = System.nanoTime();
        long sequential = IntStream.rangeClosed(1, 10_000_000).asLongStream().sum();
        long sequentialMs = (System.nanoTime() - start) / 1_000_000;

        start = System.nanoTime();
        long parallel = IntStream.rangeClosed(1, 10_000_000).parallel().asLongStream().sum();
        long parallelMs = (System.nanoTime() - start) / 1_000_000;
        System.out.println("sum " + sequential + " (" + sequentialMs + " ms) vs " + parallel + " (" + parallelMs + " ms)");

        List<Integer> unsafe = new ArrayList<>();
        try {
            IntStream.range(0, 100_000).parallel().forEach(unsafe::add); // WRONG: shared mutable state
            System.out.println("unsafe list size: " + unsafe.size() + " (should be 100000)");
        } catch (RuntimeException e) {
            System.out.println("unsafe list threw " + e.getClass().getSimpleName());
        }

        List<Integer> safe = IntStream.range(0, 100_000).parallel().boxed().toList(); // RIGHT
        System.out.println("safe list size:   " + safe.size());
    }
}
