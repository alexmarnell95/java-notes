package features.streams.examples;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Ways to create a stream.
 */
public final class CreatingStreamsExample {

    public static void main(String[] args) {
        Stream<String> fromValues = Stream.of("a", "b", "c");
        Stream<String> fromList = List.of("x", "y").stream();
        IntStream fromArray = Arrays.stream(new int[] {1, 2, 3});
        IntStream range = IntStream.range(0, 3);                          // 0, 1, 2
        Stream<Integer> iterate = Stream.iterate(1, n -> n <= 100, n -> n * 10); // 1, 10, 100
        Stream<Map.Entry<String, Integer>> fromMap = Map.of("k", 1).entrySet().stream();
        Stream<String> lines = "line1\nline2".lines();

        System.out.println(fromValues.toList() + " " + fromList.toList() + " " + fromArray.sum() + " "
                + range.boxed().toList() + " " + iterate.toList() + " " + fromMap.count() + " " + lines.toList());
    }
}
