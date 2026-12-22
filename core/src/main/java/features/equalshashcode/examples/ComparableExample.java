package features.equalshashcode.examples;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Comparable: give a class its one natural order. compareTo() returns negative (this comes first),
 * zero (same position) or positive (this comes after).
 *
 * Comparable is implemented by the class itself, for its one obvious order (dates, versions, money).
 * A Comparator lives outside the class: use it for other orders, or classes you can't change.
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

    /** Parsed from text such as "9:05", so it sorts by number rather than by character. */
    record ClockTime(int hour, int minute) implements Comparable<ClockTime> {
        static ClockTime parse(String text) {
            String[] parts = text.split(":");                  // split takes a regex: for a dot, use "\\."
            return new ClockTime(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        }

        @Override
        public int compareTo(ClockTime other) {
            int byHour = Integer.compare(hour, other.hour);    // not hour - other.hour: that can overflow
            return byHour != 0 ? byHour : Integer.compare(minute, other.minute);
        }

        @Override
        public String toString() {
            return "%d:%02d".formatted(hour, minute);
        }
    }

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>(List.of(
                new Student("Bob", 72), new Student("Alice", 91), new Student("Carol", 72)));
        Collections.sort(students);                            // uses compareTo
        System.out.println(students);                          // Alice 91, Bob 72, Carol 72

        List<String> text = new ArrayList<>(List.of("10:30", "9:05", "9:45"));
        Collections.sort(text);
        System.out.println(text);                              // [10:30, 9:05, 9:45]: wrong, '1' sorts before '9'
        List<ClockTime> times = new ArrayList<>();
        for (String t : text) {
            times.add(ClockTime.parse(t));
        }
        Collections.sort(times);
        System.out.println(times);                             // [9:05, 9:45, 10:30]
    }
}
