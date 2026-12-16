package features.equalshashcode.questions.attempts;

import java.sql.SQLOutput;

public class Q7 {
  static class ColourPoint extends Q3.Point {
    private final String colour;
    ColourPoint(int x, int y, String colour) {
      super(x, y);
      this.colour = colour;
    }

    @Override
    public boolean equals(Object o) {
      if (!(o instanceof ColourPoint other)) {
        return false;
      }
      return super.equals(o) && colour.equals(other.colour);
    }
  }

  record ColouredPoint(Q6.Point point, String colour) {
  }

  static void main() {
    Q3.Point a = new  Q3.Point(1,2);
    ColourPoint b = new ColourPoint(1, 2, "Red");

    System.out.println(a.equals(b));
    System.out.println(b.equals(a)); // this breaks symmetry, as a equals b, but b !equals a

    // to fix the above use a record that has a point, and compare those
    Q6.Point c = new Q6.Point(1,2);
    ColouredPoint d = new ColouredPoint(c, "Red");

    System.out.println(c.equals(d)); // both are flase, therefore symmetric
    System.out.println(d.equals(c));
    System.out.println(d.point().equals(c)); // actual Points are the same
  }
}
