package features.equalshashcode.questions.attempts;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Q3 {

  static class Point {
    private final int x;
    private final int y;

    Point(int x, int y) {
      this.x = x;
      this.y = y;
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (!(o instanceof Point other)) {
        return false;
      }
      return (x == other.x && y == other.y);
    }

    @Override
    public int hashCode() {
      return Objects.hash(x, y);
    }

    @Override
    public String toString() {
      return "Point(" + x + ", " + y + ")";
    }
  }

  static void main() {
    Point point1 = new Point(1,2);
    Point point2 = new Point(1,2);

    System.out.println(point1 == point2);
    System.out.println(point1.equals(point2));
    System.out.println(point1.hashCode() == point2.hashCode());

    Set<Point> pointSet = new HashSet<>();
    pointSet.add(point1);
    pointSet.add(point2);

    System.out.println(pointSet.size());
    System.out.println(pointSet.contains(new Point(1,2)));
  }
}
