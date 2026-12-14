package features.streams.questions.answers;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Q5: Grouping and partitioning.
 *
 * groupingBy(classifier) builds Map<Key, List<T>>. Its optional second argument is a DOWNSTREAM collector
 * that says what to do with each group instead of making a list: counting(), mapping(f, toList()),
 * averagingInt(f), summingInt(f), maxBy(comparator), and so on.
 *
 * Remember:
 * - groupingBy(f)                        -> Map<K, List<T>>
 *   groupingBy(f, counting())            -> Map<K, Long>
 *   groupingBy(f, mapping(g, toList()))  -> Map<K, List<R>>
 *   groupingBy(f, TreeMap::new, ...)     -> sorted keys
 * - partitioningBy(predicate) always gives exactly two keys, true and false, even if one group is empty.
 */
public final class Q5 {

    public static void main(String[] args) {
        Map<String, List<Q2.Person>> byCity = Q2.PEOPLE.stream()
                .collect(Collectors.groupingBy(Q2.Person::city));
        System.out.println("groups:   " + byCity.keySet());

        Map<String, Long> countByCity = Q2.PEOPLE.stream()
                .collect(Collectors.groupingBy(Q2.Person::city, TreeMap::new, Collectors.counting()));
        System.out.println("counts:   " + countByCity);

        Map<String, List<String>> namesByCity = Q2.PEOPLE.stream()
                .collect(Collectors.groupingBy(Q2.Person::city, TreeMap::new,
                        Collectors.mapping(Q2.Person::name, Collectors.toList())));
        System.out.println("names:    " + namesByCity);

        Map<String, Double> averageAge = Q2.PEOPLE.stream()
                .collect(Collectors.groupingBy(Q2.Person::city, TreeMap::new, Collectors.averagingInt(Q2.Person::age)));
        System.out.println("avg age:  " + averageAge);

        Map<Boolean, List<String>> thirtyPlus = Q2.PEOPLE.stream()
                .collect(Collectors.partitioningBy(p -> p.age() >= 30,
                        Collectors.mapping(Q2.Person::name, Collectors.toList())));
        System.out.println("30+:      " + thirtyPlus); // {false=[Bob, Eve], true=[Carol, Alice, Dave]}
    }
}
