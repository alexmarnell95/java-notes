package algorithms.sorting.examples;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * What to use in real code: Arrays.sort and List.sort.
 */
public final class JdkSortingExample {

    record Person(String name, int age) {
    }

    public static void main(String[] args) {
        int[] numbers = {5, 3, 9, 1};
        Arrays.sort(numbers);                                   // dual-pivot quicksort
        System.out.println(Arrays.toString(numbers));           // [1, 3, 5, 9]

        List<Person> people = new ArrayList<>(List.of(new Person("Bob", 30), new Person("Alice", 25), new Person("Carol", 30)));
        people.sort(Comparator.comparingInt(Person::age).reversed().thenComparing(Person::name)); // TimSort, stable
        System.out.println(people);   // [Person[name=Bob, age=30], Person[name=Carol, age=30], Person[name=Alice, age=25]]
    }
}
