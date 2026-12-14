package features.streams.examples;

import java.util.List;
import java.util.stream.IntStream;

/**
 * IntStream / mapToInt: sum, average, max and ranges without boxing. reduce for custom folds.
 */
public final class NumericStreamsExample {

    public static void main(String[] args) {
        List<String> words = List.of("one", "three", "five");

        int totalLength = words.stream().mapToInt(String::length).sum();             // 12
        double average = words.stream().mapToInt(String::length).average().orElse(0); // 4.0
        int product = IntStream.rangeClosed(1, 5).reduce(1, (a, b) -> a * b);        // 120
        List<Integer> squares = IntStream.range(0, 5).map(i -> i * i).boxed().toList();

        System.out.println(totalLength + " " + average + " " + product + " " + squares);
    }
}
