package features.streams.examples;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Common collectors: toMap, groupingBy (with downstream collectors), partitioningBy, joining.
 */
public final class CollectorsExample {

    public static void main(String[] args) {
        List<String> words = List.of("apple", "avocado", "banana", "blueberry", "cherry");

        Map<String, Integer> lengths = words.stream()
                .collect(Collectors.toMap(Function.identity(), String::length));
        Map<Character, List<String>> byLetter = words.stream()
                .collect(Collectors.groupingBy(w -> w.charAt(0)));
        Map<Character, Long> countByLetter = words.stream()
                .collect(Collectors.groupingBy(w -> w.charAt(0), Collectors.counting()));
        Map<Boolean, List<String>> longOrShort = words.stream()
                .collect(Collectors.partitioningBy(w -> w.length() > 6));
        String joined = words.stream().collect(Collectors.joining(" | "));

        System.out.println(lengths);
        System.out.println(byLetter);
        System.out.println(countByLetter);
        System.out.println(longOrShort);
        System.out.println(joined);
    }
}
