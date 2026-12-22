package features.generics.examples;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Why library methods say <T extends Comparable<? super T>> and Comparator<? super T>.
 *
 * Puppy inherits compareTo from Dog, so it implements Comparable<Dog>, not Comparable<Puppy>.
 * - <T extends Comparable<T>> with T = Puppy asks for Comparable<Puppy>: rejected.
 * - <T extends Comparable<? super T>> asks for "comparable to Puppy or a parent of it": accepted.
 *
 * It's PECS: a comparator CONSUMES the Ts you hand it, so it's "super". A Comparator<Dog> can compare
 * Puppies. Collections.sort, Collections.max and List.sort are all declared this way.
 */
public final class ComparableSuperExample {

    static class Dog implements Comparable<Dog> {
        private final String name;
        private final int age;

        Dog(String name, int age) {
            this.name = name;
            this.age = age;
        }

        String name() {
            return name;
        }

        @Override
        public int compareTo(Dog other) {
            return Integer.compare(age, other.age);
        }

        @Override
        public String toString() {
            return name + "(" + age + ")";
        }
    }

    static final class Puppy extends Dog {
        Puppy(String name, int age) {
            super(name, age);
        }
    }

    static <T extends Comparable<T>> T minStrict(List<T> list) {
        return min(list);
    }

    static <T extends Comparable<? super T>> T min(List<T> list) {
        T best = list.get(0);
        for (T item : list) {
            if (item.compareTo(best) < 0) {
                best = item;
            }
        }
        return best;
    }

    static <T> T minBy(List<T> list, Comparator<? super T> comparator) {
        T best = list.get(0);
        for (T item : list) {
            if (comparator.compare(item, best) < 0) {
                best = item;
            }
        }
        return best;
    }

    /**
     * Everything together: the keys whose value is above a limit.
     * - Map<? extends K, ? extends V>: we only read from the map, so it's a producer.
     * - V extends Comparable<? super V>: the values can be compared, even if a parent class wrote compareTo.
     */
    static <K, V extends Comparable<? super V>> List<K> keysAbove(Map<? extends K, ? extends V> map, V limit) {
        List<K> result = new ArrayList<>();
        for (Map.Entry<? extends K, ? extends V> entry : map.entrySet()) {
            if (entry.getValue().compareTo(limit) > 0) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    public static void main(String[] args) {
        List<Dog> dogs = List.of(new Dog("Rex", 9), new Dog("Ace", 4));
        List<Puppy> puppies = List.of(new Puppy("Bo", 1), new Puppy("Al", 2));
        System.out.println(minStrict(dogs));                          // Ace(4)
        // minStrict(puppies);  <- compile error: Puppy doesn't implement Comparable<Puppy>
        Puppy youngest = min(puppies);                                // returns a Puppy, not a Dog
        System.out.println(youngest);                                 // Bo(1)

        Comparator<Dog> byName = Comparator.comparing(Dog::name);
        System.out.println(minBy(puppies, byName));                   // Al(2): a Comparator<Dog> on Puppies

        List<Puppy> sorted = new ArrayList<>(puppies);
        sorted.sort(byName);                                          // the JDK does the same
        System.out.println(sorted);                                   // [Al(2), Bo(1)]

        System.out.println(keysAbove(Map.of("a", 1, "b", 5), 3));     // [b]
        System.out.println(keysAbove(Map.of(1, new Puppy("Bo", 1), 2, new Puppy("Al", 3)), new Puppy("x", 2))); // [2]
    }
}
