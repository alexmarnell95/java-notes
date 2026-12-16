package features.equalshashcode.questions.attempts;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Q5 {
  static class Point {
    private int x;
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

    public void setX(int val) {
      x = val;
    }
  }

  static void main() {
    Point a = new Point(1,2);

    Set<Point> pointSet = new HashSet<>();
    pointSet.add(a);

    System.out.println(pointSet.size());
    System.out.println(pointSet.contains(a));

    // modifying a
    a.setX(10);
    System.out.println(pointSet.contains(a));

    pointSet.remove(a);
    System.out.println(pointSet.size());


  }
}
