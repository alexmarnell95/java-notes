package features.streams.questions.answers;

import java.util.stream.IntStream;

/**
 * Q3: Numbers: reduce, sum, average.
 *
 * mapToInt gives an IntStream of plain ints. It avoids boxing every number into an Integer, and it has
 * number methods built in: sum(), average(), min(), max(), summaryStatistics().
 *
 * Remember:
 * - IntStream/LongStream/DoubleStream: sum() returns a number, but average()/min()/max() return an
 *   OptionalDouble or OptionalInt, because the stream might be empty.
 * - reduce(identity, accumulator): the identity is the starting value, and the result for an empty
 *   stream (0 for sum, 1 for product).
 * - IntStream.range(0, n) excludes n. rangeClosed(1, n) includes it.
 * - Go back to objects with .boxed() or mapToObj(...).
 */
public final class Q3 {

    public static void main(String[] args) {
        int total = Q2.PEOPLE.stream().mapToInt(Q2.Person::age).sum();
        double average = Q2.PEOPLE.stream().mapToInt(Q2.Person::age).average().orElse(0);
        int viaReduce = Q2.PEOPLE.stream().map(Q2.Person::age).reduce(0, Integer::sum);

        System.out.println("total " + total + ", average " + average + ", reduce " + viaReduce);
        System.out.println("1..100 = " + IntStream.rangeClosed(1, 100).sum()); // 5050
        System.out.println(Q2.PEOPLE.stream().mapToInt(Q2.Person::age).summaryStatistics());
    }
}
