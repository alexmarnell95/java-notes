package features.streams.questions.answers;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Q4: Collectors: toMap, joining.
 *
 * toMap throws IllegalStateException ("Duplicate key") if two elements produce the same key. Fix it by
 * passing a MERGE function that says what to do with the two values: keep one, or combine them.
 *
 * Remember:
 * - toMap(keyFn, valueFn) for unique keys. toMap(keyFn, valueFn, mergeFn) when keys can repeat.
 *   toMap(keyFn, valueFn, mergeFn, TreeMap::new) to choose the map type.
 * - If you want ALL the values for each key, you want groupingBy (Q5), not toMap.
 * - joining(delimiter, prefix, suffix) builds strings: no more StringBuilder loops.
 */
public final class Q4 {

    public static void main(String[] args) {
        Map<String, Integer> ageByName = Q2.PEOPLE.stream()
                .collect(Collectors.toMap(Q2.Person::name, Q2.Person::age));
        System.out.println(ageByName);

        try {
            Q2.PEOPLE.stream().collect(Collectors.toMap(Q2.Person::city, Q2.Person::name));
        } catch (IllegalStateException e) {
            System.out.println("without merge: " + e.getMessage());
        }

        Map<String, String> namesByCity = Q2.PEOPLE.stream()
                .collect(Collectors.toMap(Q2.Person::city, Q2.Person::name,
                        (a, b) -> a + " & " + b,      // merge: combine the two names
                        TreeMap::new));
        System.out.println(namesByCity);

        String joined = Q2.PEOPLE.stream().map(Q2.Person::name).collect(Collectors.joining(", ", "[", "]"));
        System.out.println(joined);
    }
}
