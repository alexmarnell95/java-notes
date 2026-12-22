package features.streams.examples;

import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Streams are lazy: nothing runs until the terminal operation asks for a result. Elements then go through
 * the WHOLE pipeline one at a time, so a short-circuiting operation (findFirst, anyMatch, limit) can stop
 * early and never look at the rest. That's also what makes infinite streams possible.
 *
 * A stream can only be used once. To go again, make a new one from the source.
 */
public final class LazyStreamsExample {

    public static void main(String[] args) {
        Stream<Integer> notRun = Stream.of(1, 2).peek(n -> System.out.println("never printed"));
        System.out.println("no terminal operation, so nothing happened");

        int found = Stream.of(3, 8, 5, 12)
                .peek(n -> System.out.print("[see " + n + "] "))      // peek: look without changing (for debugging)
                .filter(n -> n % 2 == 0)
                .map(n -> n * 100)
                .findFirst()
                .orElse(-1);
        System.out.println(found);                                    // [see 3] [see 8] 800: 5 and 12 never seen

        Stream<String> once = Stream.of("a", "b");
        System.out.println(once.count());                             // 2
        try {
            once.toList();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());                       // stream has already been operated upon or closed
        }

        System.out.println(Stream.iterate(100, n -> n - 7).limit(4).toList());    // [100, 93, 86, 79]: endless without limit
        System.out.println(Stream.generate(() -> "z").limit(3).collect(Collectors.joining())); // zzz
        System.out.println(notRun.isParallel());                      // false
    }
}
