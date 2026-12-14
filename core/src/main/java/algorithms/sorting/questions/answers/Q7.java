package algorithms.sorting.questions.answers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Q7: A generic, stable sort with a Comparator.
 *
 * The same merge sort as Q4, but generic: comparator.compare(a, b) <= 0 replaces a <= b.
 * <? super T>: a Comparator<Object> or Comparator<Person> can sort a List<Employee> too (generics PECS).
 *
 * Multi-key sorting with a STABLE sort: sort by the LEAST important key first (name), then by the most
 * important (department). Stability keeps the name order within each department. That's why Java's
 * object sorts are stable. (A single comparator does it in one pass:
 * comparing(Employee::department).thenComparing(Employee::name).)
 *
 * Remember:
 * - Generic algorithms take a Comparator<? super T>.
 * - Stable sort + sorting by keys in reverse order of importance = multi-key sort.
 * - Build the result in a temporary list and copy it back, because you can't create a `new T[]`.
 */
public final class Q7 {

    record Employee(String name, String department) {
    }

    static <T> void sort(List<T> list, Comparator<? super T> comparator) {
        if (list.size() < 2) {
            return;
        }
        int mid = list.size() / 2;
        List<T> left = new ArrayList<>(list.subList(0, mid));
        List<T> right = new ArrayList<>(list.subList(mid, list.size()));
        sort(left, comparator);
        sort(right, comparator);

        int l = 0;
        int r = 0;
        for (int k = 0; k < list.size(); k++) {
            if (r >= right.size() || (l < left.size() && comparator.compare(left.get(l), right.get(r)) <= 0)) {
                list.set(k, left.get(l++));       // <= keeps it stable
            } else {
                list.set(k, right.get(r++));
            }
        }
    }

    public static void main(String[] args) {
        List<Employee> staff = new ArrayList<>(List.of(
                new Employee("Dave", "IT"), new Employee("Alice", "Sales"), new Employee("Carol", "IT"),
                new Employee("Bob", "Sales"), new Employee("Eve", "IT")));

        sort(staff, Comparator.comparing(Employee::name));
        sort(staff, Comparator.comparing(Employee::department));
        staff.forEach(e -> System.out.println(e.department() + " " + e.name()));
        // IT Carol, IT Dave, IT Eve, Sales Alice, Sales Bob
    }
}
