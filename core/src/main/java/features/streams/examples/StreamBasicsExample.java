package features.streams.examples;

import java.util.List;

/**
 * A stream is a pipeline that processes elements: source -> intermediate operations -> terminal operation.
 *
 * Unlike a collection, a stream stores nothing, doesn't change its source, is lazy, and is used only once.
 *
 * INTERMEDIATE operations return another stream, and do nothing by themselves:
 *   filter, map, flatMap, distinct, sorted, limit, skip, peek
 * TERMINAL operations run the pipeline and give a result:
 *   toList, collect, count, sum, reduce, forEach, findFirst, anyMatch, min, max
 */
public final class StreamBasicsExample {

    public static void main(String[] args) {
        List<String> words = List.of("kiwi", "apple", "fig", "banana", "apple");

        List<String> result = words.stream()     // source
                .filter(w -> w.length() > 3)     // intermediate: keep matching
                .map(String::toUpperCase)        // intermediate: transform
                .distinct()                      // intermediate: remove duplicates
                .sorted()                        // intermediate: natural order
                .toList();                       // terminal: collect to an unmodifiable list
        System.out.println(result);              // [APPLE, BANANA, KIWI]
        System.out.println(words);               // [kiwi, apple, fig, banana, apple]: unchanged

        long count = words.stream().filter(w -> w.startsWith("a")).count();
        boolean anyLong = words.stream().anyMatch(w -> w.length() > 5);
        System.out.println(count + " " + anyLong); // 2 true
    }
}
