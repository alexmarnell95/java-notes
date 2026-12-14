package features.streams.examples;

import java.util.List;

/**
 * flatMap: each element becomes a stream of elements, and those streams are joined into one.
 */
public final class FlatMapExample {

    public static void main(String[] args) {
        List<List<Integer>> nested = List.of(List.of(1, 2), List.of(3), List.of(4, 5));
        List<Integer> flat = nested.stream().flatMap(List::stream).toList();
        System.out.println(flat);                       // [1, 2, 3, 4, 5]

        List<String> lines = List.of("a b", "c d e");
        long words = lines.stream().flatMap(line -> List.of(line.split(" ")).stream()).count();
        System.out.println(words);                      // 5
    }
}
