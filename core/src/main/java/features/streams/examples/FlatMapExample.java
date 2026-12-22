package features.streams.examples;

import java.util.Arrays;
import java.util.List;

/**
 * flatMap: each element becomes a stream of elements, and those streams are joined into one.
 * map gives one result per element; flatMap gives none, one or many.
 */
public final class FlatMapExample {

    record Album(String name, List<String> tracks) {
    }

    public static void main(String[] args) {
        List<List<Integer>> nested = List.of(List.of(1, 2), List.of(3), List.of());
        System.out.println(nested.stream().flatMap(List::stream).toList());   // [1, 2, 3]

        List<String> lines = List.of("b a", "c a b");
        List<String> letters = lines.stream()
                .flatMap(line -> Arrays.stream(line.split(" ")))              // each line becomes several words
                .distinct()
                .sorted()
                .toList();
        System.out.println(letters);                                          // [a, b, c]

        List<Album> albums = List.of(new Album("One", List.of("x", "y")), new Album("Two", List.of("z")));
        System.out.println(albums.stream().map(Album::tracks).toList());      // [[x, y], [z]]: map keeps the nesting
        System.out.println(albums.stream().flatMap(a -> a.tracks().stream()).toList()); // [x, y, z]
    }
}
