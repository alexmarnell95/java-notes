package features.equalshashcode.examples;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Comparable: give a class its one natural order. compareTo() returns negative (this comes first),
 * zero (same position) or positive (this comes after).
 */
public final class ComparableExample {

    record Student(String name, int grade) implements Comparable<Student> {
        @Override
        public int compareTo(Student other) {
            int byGrade = Integer.compare(other.grade, grade); // highest grade first (note: other before this)
            if (byGrade != 0) {
                return byGrade;
            }
            return name.compareTo(other.name);                 // tie-break: by name A-Z
        }
    }

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>(List.of(
                new Student("Bob", 72), new Student("Alice", 91), new Student("Carol", 72)));
        Collections.sort(students); // uses compareTo
        System.out.println(students); // Alice 91, Bob 72, Carol 72
    }
}
