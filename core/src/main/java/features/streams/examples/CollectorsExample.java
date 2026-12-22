package features.streams.examples;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Common collectors: toMap and joining. (See GroupingExample for groupingBy and partitioningBy.)
 *
 *   toMap(key, value)                       throws IllegalStateException if two elements have the same key
 *   toMap(key, value, merge)                merge(old, new) decides what to keep
 *   toMap(key, value, merge, TreeMap::new)  also chooses the type of map
 */
public final class CollectorsExample {

    record Film(String title, int year) {
    }

    public static void main(String[] args) {
        List<Film> films = List.of(new Film("Up", 2009), new Film("Jaws", 1975), new Film("Avatar", 2009));

        Map<String, Integer> yearOf = films.stream()
                .collect(Collectors.toMap(Film::title, Film::year));
        System.out.println(yearOf.get("Jaws"));                  // 1975

        try {
            films.stream().collect(Collectors.toMap(Film::year, Film::title)); // two films from 2009
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());                  // Duplicate key 2009 (attempted merging values Up and Avatar)
        }

        Map<Integer, String> byYear = films.stream()
                .collect(Collectors.toMap(Film::year, Film::title, (a, b) -> a + " + " + b, TreeMap::new));
        System.out.println(byYear);                              // {1975=Jaws, 2009=Up + Avatar}

        System.out.println(films.stream().map(Film::title).collect(Collectors.joining(" | "))); // Up | Jaws | Avatar
        System.out.println(films.stream().map(Film::title)
                .collect(Collectors.joining(", ", "<", ">")));   // <Up, Jaws, Avatar>: separator, prefix, suffix
    }
}
