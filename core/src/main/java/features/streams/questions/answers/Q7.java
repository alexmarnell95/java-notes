package features.streams.questions.answers;

import java.util.Arrays;
import java.util.List;

/**
 * Q7: flatMap.
 *
 * map turns each element into ONE element. flatMap turns each element into a STREAM of elements, then
 * joins all those streams into one ("flattens" them). Use it when each element contains several things
 * you want to process together.
 *
 * Remember:
 * - map:     Stream<Order> -> Stream<List<String>>   (a stream of lists)
 *   flatMap: Stream<Order> -> Stream<String>         (one stream of all the items)
 * - The function passed to flatMap must return a Stream: list.stream(), Arrays.stream(array), Stream.of(...).
 * - mapMulti (Java 16+) is an alternative that pushes elements to a consumer instead of returning a stream.
 */
public final class Q7 {

    record Order(int id, List<String> items) {
    }

    public static void main(String[] args) {
        List<String> sentences = List.of("the quick brown fox", "the lazy dog", "quick quick");
        List<String> words = sentences.stream()
                .flatMap(sentence -> Arrays.stream(sentence.split(" ")))
                .distinct()
                .sorted()
                .toList();
        System.out.println(words); // [brown, dog, fox, lazy, quick, the]

        List<Order> orders = List.of(new Order(1, List.of("pen", "ink")), new Order(2, List.of("paper")));
        List<String> allItems = orders.stream().flatMap(o -> o.items().stream()).toList();
        System.out.println(allItems); // [pen, ink, paper]
    }
}
