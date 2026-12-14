package features.equalshashcode.examples;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * equals() and hashCode(): the standard way to write them. Always override both, using the same fields.
 */
public final class EqualsHashCodeExample {

    static final class Employee {
        private final String id;
        private final String name;   // may be null

        Employee(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {                    // must take Object, not Employee
            if (this == o) {
                return true;                                 // same object
            }
            if (!(o instanceof Employee other)) {
                return false;                                // wrong type, or null
            }
            return id.equals(other.id)
                    && Objects.equals(name, other.name);     // null-safe for fields that may be null
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);                   // same fields as equals()
        }

        @Override
        public String toString() {
            return "Employee(" + id + ", " + name + ")";
        }
    }

    public static void main(String[] args) {
        Employee a = new Employee("E1", "Alice");
        Employee b = new Employee("E1", "Alice");
        System.out.println(a.equals(b));                     // true
        System.out.println(a.hashCode() == b.hashCode());    // true

        Set<Employee> set = new HashSet<>(Set.of(a));
        System.out.println(set.contains(b));                 // true
    }
}
