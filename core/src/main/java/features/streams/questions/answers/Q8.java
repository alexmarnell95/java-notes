package features.streams.questions.answers;

import java.util.List;
import java.util.stream.Stream;

/**
 * Q8: Laziness, reuse and infinite streams.
 *
 * Streams process ONE ELEMENT AT A TIME through the whole pipeline, not one step at a time over all
 * elements. findFirst is SHORT-CIRCUITING: once it has an answer, the remaining elements are never touched.
 *
 * Remember:
 * - Laziness + short-circuiting (findFirst, anyMatch, limit) means a stream may do much less work than
 *   the equivalent "process everything at each step" code.
 * - A stream can be used only ONCE. A second terminal operation throws IllegalStateException
 *   ("stream has already been operated upon or closed"). Create a new stream from the source instead.
 * - Infinite streams (Stream.iterate, Stream.generate) need a short-circuiting step such as limit or
 *   takeWhile, or they never end.
 * - peek is for debugging only. Don't put logic in it.
 */
public final class Q8 {

    public static void main(String[] args) {
        String first = List.of("apple", "banana", "cherry", "date").stream()
                .peek(s -> System.out.println("  looking at " + s))
                .filter(s -> s.length() > 5)
                .peek(s -> System.out.println("  passed filter: " + s))
                .map(String::toUpperCase)
                .findFirst()
                .orElse("none");
        System.out.println("result: " + first + " (cherry and date were never looked at)");

        Stream<String> stream = Stream.of("a", "b");
        stream.forEach(s -> { });
        try {
            stream.forEach(s -> { });
        } catch (IllegalStateException e) {
            System.out.println("reuse: " + e.getMessage());
        }

        List<Integer> powers = Stream.iterate(1, n -> n * 2).limit(10).toList();
        System.out.println("powers of 2: " + powers);
    }
}
