package features.generics.questions.answers;

import java.util.Map;

/**
 * Q12: Putting it together.
 *
 *   static <K, V extends Comparable<? super V>> K keyWithMaxValue(Map<K, ? extends V> map)
 *
 * - <K, V ...>: a generic method with two type parameters (Q3).
 * - V extends Comparable<...>: we need to compare values, so V must be comparable (Q4).
 * - Comparable<? super V>: V may inherit compareTo from a SUPERCLASS. Below, Manager has no compareTo
 *   of its own: it inherits Employee's, which compares Employees. So Manager is Comparable<Employee>, not
 *   Comparable<Manager>, and a plain <V extends Comparable<V>> would reject it (Q9). Q6's PECS: compareTo
 *   CONSUMES a V, so it's "super".
 * - Map<K, ? extends V>: the map only PRODUCES values, so we accept any subtype of V (Q5).
 *
 * Remember:
 * - <T extends Comparable<? super T>> is the standard bound for "anything sortable". You'll see it in
 *   Collections.sort and Collections.max.
 * - Write the simple version first, then widen it with wildcards only where callers need it.
 */
public final class Q12 {

    static <K, V extends Comparable<? super V>> K keyWithMaxValue(Map<K, ? extends V> map) {
        K bestKey = null;
        V bestValue = null;
        for (Map.Entry<K, ? extends V> entry : map.entrySet()) {
            if (bestValue == null || entry.getValue().compareTo(bestValue) > 0) {
                bestKey = entry.getKey();
                bestValue = entry.getValue();
            }
        }
        return bestKey;
    }

    static class Employee implements Comparable<Employee> {
        private final int salary;

        Employee(int salary) {
            this.salary = salary;
        }

        @Override
        public int compareTo(Employee other) {
            return Integer.compare(salary, other.salary);
        }
    }

    static final class Manager extends Employee { // Comparable<Employee>, NOT Comparable<Manager>
        Manager(int salary) {
            super(salary);
        }
    }

    public static void main(String[] args) {
        System.out.println(keyWithMaxValue(Map.of("apples", 3, "pears", 7, "plums", 5))); // pears

        Map<String, Manager> managers = Map.of("Alice", new Manager(90_000), "Bob", new Manager(120_000));
        System.out.println(keyWithMaxValue(managers)); // Bob: only compiles because of "? super V"
    }
}
