package features.lambdas.examples;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A lambda can use local variables from the method around it, but only ones that are final or "effectively
 * final": never reassigned after they're first set. The lambda takes a COPY of the value, and might run
 * later or on another thread, so changing the original wouldn't make sense.
 *
 * Fields aren't restricted, because the lambda captures `this` rather than the value.
 */
public final class CapturingVariablesExample {

    public static void main(String[] args) {
        List<Integer> prices = List.of(5, 20, 35);

        int limit = 10;                                          // effectively final: never reassigned
        prices.forEach(p -> System.out.print(p > limit ? "high " : "low ")); // low high high
        System.out.println();

        int total = 0;
        // prices.forEach(p -> total += p);
        //     ^ compile error: local variables referenced from a lambda expression must be final or
        //       effectively final

        for (int p : prices) {                                   // fix 1: an ordinary loop
            total += p;
        }
        System.out.println(total);                               // 60
        System.out.println(prices.stream().mapToInt(p -> p).sum());       // 60: fix 2, let a stream do it
        System.out.println(prices.stream().filter(p -> p > limit).count()); // 2

        AtomicInteger seen = new AtomicInteger();                // the variable never changes, its contents do
        prices.forEach(p -> seen.addAndGet(p));
        System.out.println(seen.get());                          // 60: works, but usually a sign you want a stream

        for (int i = 0; i < 2; i++) {
            int copy = i;                                        // i changes, so capture a fresh variable
            Runnable r = () -> System.out.print("run " + copy + " ");
            r.run();                                             // run 0 run 1
        }
        System.out.println();
    }
}
