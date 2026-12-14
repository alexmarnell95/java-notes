package features.streams.questions.answers;

import java.util.List;

/**
 * Q2: filter, map, sorted, toList.
 *
 * Remember:
 * - filter(Predicate) keeps elements that match. map(Function) converts each element.
 *   sorted() uses natural order; sorted(Comparator) uses a custom order.
 * - Filter EARLY: it means later steps process fewer elements.
 * - .toList() (Java 16+) returns an UNMODIFIABLE list. Use .collect(Collectors.toList()) or
 *   Collectors.toCollection(ArrayList::new) if you need to change it afterwards.
 */
public final class Q2 {

    record Person(String name, int age, String city) {
    }

    static final List<Person> PEOPLE = List.of(
            new Person("Carol", 35, "London"),
            new Person("Alice", 30, "Paris"),
            new Person("Bob", 25, "London"),
            new Person("Dave", 41, "Berlin"),
            new Person("Eve", 28, "Paris"));

    public static void main(String[] args) {
        List<String> names = PEOPLE.stream()
                .filter(p -> p.age() >= 30)
                .map(Person::name)
                .map(String::toUpperCase)
                .sorted()
                .toList();
        System.out.println(names); // [ALICE, CAROL, DAVE]
    }
}
