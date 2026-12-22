package algorithms.sorting.examples;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * What to use in real code: Arrays.sort and List.sort.
 *
 *   int[] and other primitives   dual-pivot quicksort: fast and in place. Not stable, but you can't tell two equal
 *                                ints apart, so it doesn't matter
 *   Object[] and List            TimSort (merge sort + insertion sort): STABLE, so sorting by one field and then
 *                                another works. Very fast on partly sorted data
 */
public final class JdkSortingExample {

    record Person(String name, int age) {
    }

    public static void main(String[] args) {
        int[] numbers = {5, 3, 9, 1};
        Arrays.sort(numbers);
        System.out.println(Arrays.toString(numbers));           // [1, 3, 5, 9]

        List<Person> people = new ArrayList<>(List.of(new Person("Bob", 30), new Person("Alice", 25), new Person("Carol", 30)));
        people.sort(Comparator.comparingInt(Person::age).reversed().thenComparing(Person::name));
        System.out.println(people);   // [Person[name=Bob, age=30], Person[name=Carol, age=30], Person[name=Alice, age=25]]

        // Checking your own sort: compare it with the JDK's on random data, and time both on copies
        int[] mine = new Random(1).ints(50_000, 0, 1_000_000).toArray(); // 50,000 values from 0 to 999,999
        int[] expected = mine.clone();
        Arrays.sort(expected);
        long start = System.nanoTime();
        QuickSortExample.quickSortHoare(mine, 0, mine.length - 1);
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println(Arrays.equals(mine, expected));      // true
        System.out.println("quick sort took " + ms + " ms");
    }
}
