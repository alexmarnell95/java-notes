package features.streams.examples;

import java.util.List;

/**
 * The basic pipeline: source -> filter / map / sorted -> terminal operation.
 */
public final class StreamBasicsExample {

    public static void main(String[] args) {
        List<String> words = List.of("kiwi", "apple", "fig", "banana", "apple");

        List<String> result = words.stream()
                .filter(w -> w.length() > 3)     // keep matching
                .map(String::toUpperCase)        // transform
                .distinct()                      // remove duplicates
                .sorted()                        // natural order
                .toList();                       // terminal: collect to an unmodifiable list
        System.out.println(result);              // [APPLE, BANANA, KIWI]

        long count = words.stream().filter(w -> w.startsWith("a")).count();
        boolean anyLong = words.stream().anyMatch(w -> w.length() > 5);
        System.out.println(count + " " + anyLong); // 2 true
    }
}
