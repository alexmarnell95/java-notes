package features.generics.questions.answers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Q9: Comparable<? super T> and Comparator<? super T>.
 *
 * Manager inherits compareTo(Employee) from Employee. So Manager implements Comparable<Employee>, NOT
 * Comparable<Manager>. Q4's bound <T extends Comparable<T>> asks for a Comparable<Manager>, so
 * maxStrict(managers) doesn't compile.
 *
 * <T extends Comparable<? super T>> asks for "comparable to T, or to some supertype of T". With
 * T = Manager, Comparable<Employee> fits, because Employee is a supertype of Manager. It's PECS (Q6):
 * compareTo CONSUMES a T (it takes one as its argument), and anything that can compare two Employees
 * can compare two Managers.
 *
 * Comparator works the same way. A Comparator<Employee> can compare Managers, so maxBy takes a
 * Comparator<? super T>. With a plain Comparator<T>, the List<Manager> says T = Manager, but the
 * Comparator<Employee> says T = Employee, so maxBy(managers, byName) wouldn't compile.
 *
 * Collections.sort is declared <T extends Comparable<? super T>> void sort(List<T> list), so it
 * accepts a List<Manager> for the same reason max does.
 *
 * Remember:
 * - <T extends Comparable<? super T>> is the standard bound for "sortable". Collections.sort and
 *   Collections.max use it.
 * - Comparator parameters are almost always Comparator<? super T>: List.sort, Stream.max and the TreeMap
 *   constructor all take one.
 * - Adding "? super" doesn't change the method body, only which callers are accepted.
 */
public final class Q9 {

    static class Employee implements Comparable<Employee> {
        private final String name;
        private final int salary;

        Employee(String name, int salary) {
            this.name = name;
            this.salary = salary;
        }

        String name() {
            return name;
        }

        int salary() {
            return salary;
        }

        @Override
        public int compareTo(Employee other) {
            return Integer.compare(salary, other.salary);
        }

        @Override
        public String toString() {
            return name + " (" + salary + ")";
        }
    }

    static final class Manager extends Employee { // Comparable<Employee>, NOT Comparable<Manager>
        Manager(String name, int salary) {
            super(name, salary);
        }
    }

    static <T extends Comparable<T>> T maxStrict(List<T> list) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("empty list");
        }
        T best = list.get(0);
        for (T item : list) {
            if (item.compareTo(best) > 0) {
                best = item;
            }
        }
        return best;
    }

    static <T extends Comparable<? super T>> T max(List<T> list) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("empty list");
        }
        T best = list.get(0);
        for (T item : list) {
            if (item.compareTo(best) > 0) {  // compareTo takes "some supertype of T": a T fits
                best = item;
            }
        }
        return best;
    }

    static <T> T maxBy(List<T> list, Comparator<? super T> comparator) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("empty list");
        }
        T best = list.get(0);
        for (T item : list) {
            if (comparator.compare(item, best) > 0) {
                best = item;
            }
        }
        return best;
    }

    public static void main(String[] args) {
        List<Employee> employees = List.of(new Employee("Alice", 50_000), new Employee("Bob", 70_000));
        List<Manager> managers = List.of(new Manager("Carol", 120_000), new Manager("Dave", 90_000));
        Comparator<Employee> byName = Comparator.comparing(Employee::name);

        System.out.println(maxStrict(employees));     // Bob (70000)
        // maxStrict(managers);   <- compile error: inference variable T has incompatible equality
        //                           constraints Employee,Manager
        //                           (Manager is a Comparable<Employee>, not a Comparable<Manager>)

        Manager top = max(managers);                  // T = Manager, so no cast
        System.out.println(top);                      // Carol (120000)

        System.out.println(maxBy(managers, byName));  // Dave (90000)
        // With Comparator<T> comparator instead, maxBy(managers, byName) <- compile error: inference
        //   variable T has incompatible equality constraints Employee,Manager

        List<Manager> sorted = new ArrayList<>(managers);
        Collections.sort(sorted);                     // fine: same bound as max
        System.out.println(sorted);                   // [Dave (90000), Carol (120000)]
    }
}
