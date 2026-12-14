package features.equalshashcode.questions.answers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Q9: Comparator.
 *
 * Comparable vs Comparator:
 * - COMPARABLE is implemented BY the class itself and gives it ONE natural order (Q8).
 * - COMPARATOR is a separate object that defines AN order. You can have as many as you like, and you can
 *   write them for classes you don't own (e.g. String by length).
 * - Use Comparable when there's one obvious order (numbers, dates, versions). Use Comparator for every
 *   other order, or when the class has no natural order (a Person could be sorted many ways).
 *
 * Remember:
 * - Build comparators with Comparator.comparing(Person::lastName).thenComparing(Person::firstName).
 *   (Person::lastName is a method reference, covered in the lambdas topic.)
 * - Use comparingInt / comparingLong / comparingDouble for primitive fields: they avoid boxing.
 * - reversed() reverses the WHOLE comparator built so far. To reverse only one key, reverse that key's
 *   comparator on its own and pass it to thenComparing (see byLastNameThenOldest).
 * - Comparator.naturalOrder() and Comparator.reverseOrder() use a class's Comparable order.
 */
public final class Q9 {

    record Person(String firstName, String lastName, int age) {
    }

    static final Comparator<Person> BY_NAME =
            Comparator.comparing(Person::lastName).thenComparing(Person::firstName);

    static final Comparator<Person> OLDEST_FIRST =
            Comparator.comparingInt(Person::age).reversed();

    static final Comparator<Person> BY_LAST_NAME_THEN_OLDEST =
            Comparator.comparing(Person::lastName).thenComparing(OLDEST_FIRST); // only age is reversed

    static List<Person> sorted(List<Person> people, Comparator<Person> order) {
        List<Person> copy = new ArrayList<>(people);
        copy.sort(order);
        return copy;
    }

    public static void main(String[] args) {
        List<Person> people = List.of(
                new Person("Alice", "Smith", 30),
                new Person("Bob", "Jones", 45),
                new Person("Carol", "Smith", 52),
                new Person("Alice", "Jones", 28));

        System.out.println("by name:");
        sorted(people, BY_NAME).forEach(System.out::println);
        System.out.println("oldest first:");
        sorted(people, OLDEST_FIRST).forEach(System.out::println);
        System.out.println("by last name, then oldest:");
        sorted(people, BY_LAST_NAME_THEN_OLDEST).forEach(System.out::println);
    }
}
