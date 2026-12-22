package features.streams.examples;

import java.util.Map;
import java.util.function.LongSupplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * parallel() splits the work across CPU cores. It's worth it only when ALL of these are true: there's a lot
 * of data or slow CPU work per element, the source splits easily (arrays, ArrayList, ranges), and the
 * lambdas don't share mutable state. Otherwise the cost of splitting and joining makes it slower. Don't use
 * it for blocking I/O: every parallel stream shares one small thread pool. Always measure.
 */
public final class ParallelStreamsExample {

    static boolean isPrime(int n) {
        return n > 1 && IntStream.rangeClosed(2, (int) Math.sqrt(n)).noneMatch(d -> n % d == 0);
    }

    static long time(String label, LongSupplier work) {
        long start = System.nanoTime();
        long result = work.getAsLong();
        System.out.println(label + result + " in " + (System.nanoTime() - start) / 1_000_000 + " ms");
        return result;
    }

    public static void main(String[] args) {
        time("sequential: ", () -> IntStream.range(0, 2_000_000).filter(ParallelStreamsExample::isPrime).count());
        time("parallel:   ", () -> IntStream.range(0, 2_000_000).parallel().filter(ParallelStreamsExample::isPrime).count());
        // both find 148933; the parallel one is several times faster on a multi-core machine

        long[] shared = {0};
        IntStream.range(0, 1_000_000).parallel().forEach(i -> shared[0] += i);  // several threads change it at once
        System.out.println("shared total: " + shared[0]);             // usually wrong: updates get lost

        long total = IntStream.range(0, 1_000_000).parallel().asLongStream().sum(); // each thread adds up its own part
        System.out.println("sum():        " + total);                 // sum():        499999500000

        // The same goes for collections. Never forEach(list::add) or forEach(map::put) in parallel: an ArrayList or
        // HashMap can lose elements, throw, or even loop for ever. collect gives each thread its own, then joins them.
        Map<Integer, Integer> lastDigits = IntStream.range(0, 100_000).parallel().boxed()
                .collect(Collectors.toMap(i -> i, i -> i % 10));
        System.out.println("collected:    " + lastDigits.size());        // collected:    100000
    }
}
