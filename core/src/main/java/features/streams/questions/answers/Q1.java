package features.streams.questions.answers;

import java.util.List;

/**
 * Q1: What a stream is.
 *
 * A stream is a PIPELINE of operations over a sequence of elements. A collection STORES data. A stream
 * PROCESSES it: it doesn't hold elements itself, it can only be used once, and it doesn't change its source.
 *
 * INTERMEDIATE operations return another stream, and they're LAZY: nothing happens until a terminal
 * operation runs. e.g. filter, map, sorted, distinct, limit, flatMap
 * TERMINAL operations produce a result (or a side effect) and end the stream.
 * e.g. collect, toList, forEach, count, reduce, findFirst, anyMatch
 *
 * Remember:
 * - Source -> zero or more intermediate operations -> exactly one terminal operation.
 * - Without a terminal operation, nothing runs at all.
 * - Streams describe WHAT you want (declarative), not HOW to loop (imperative).
 */
public final class Q1 {

    public static void main(String[] args) {
        List<Integer> numbers = List.of(5, 2, 8, 1, 9);

        List<Integer> result = numbers.stream()   // source
                .filter(n -> n > 2)               // intermediate
                .map(n -> n * 10)                 // intermediate
                .sorted()                         // intermediate
                .toList();                        // terminal
        System.out.println(result);               // [50, 80, 90]
        System.out.println(numbers);              // the source is unchanged
    }
}
