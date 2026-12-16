package features.equalshashcode.questions.attempts;

import java.util.HashSet;
import java.util.Set;

public class Q6 {

  // Converting the Point class to a record is beneficial as they are immutable, with the equals and hashcode generated
  // from the internal components

  record Point(int x, int y) { }

  static void main() {
    Point a = new Point(1,2);
    Set<Point> points = new HashSet<>();

    points.add(a);
    System.out.println(points.size());
    System.out.println(points.contains(new Point(1,2)));
  }
}
