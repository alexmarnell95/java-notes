package features.streams.examples;

import java.util.List;
import java.util.stream.IntStream;

/**
 * IntStream / mapToInt: sum, average, max and ranges. mapToInt is better than map for numbers: map gives a
 * Stream<Integer>, which boxes every value and has no sum() or average().
 *
 * reduce(start, combine) folds all the elements into one value, for when there's no ready-made method.
 */
public final class NumericStreamsExample {

    public static void main(String[] args) {
        List<String> words = List.of("one", "three", "five");

        int totalLength = words.stream().mapToInt(String::length).sum();
        double average = words.stream().mapToInt(String::length).average().orElse(0); // empty if there are no elements
        System.out.println(totalLength + " " + average);         // 12 4.0

        int sameTotal = words.stream().map(String::length).reduce(0, Integer::sum); // start at 0, add each one
        int product = IntStream.rangeClosed(1, 5).reduce(1, (a, b) -> a * b);       // 1*2*3*4*5
        System.out.println(sameTotal + " " + product);           // 12 120

        System.out.println(IntStream.range(0, 5).sum() + " " + IntStream.rangeClosed(0, 5).sum()); // 10 15: range excludes the end
        List<Integer> squares = IntStream.range(0, 5).map(i -> i * i).boxed().toList(); // boxed: back to objects
        System.out.println(squares);                             // [0, 1, 4, 9, 16]
    }
}
