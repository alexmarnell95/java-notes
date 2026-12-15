package features.oop.questions.attempts;

import java.util.List;

public class Q6 {

  static public double totalArea(List<Q5.Shape> shapes) {
    double totalArea = 0;
    for (int i = 0; i < shapes.size(); i++) {
      totalArea += shapes.get(i).area();
    }
    return totalArea;
  }

 static public Q5.Shape larget(List<Q5.Shape> shapes) {
    double largestArea = 0;
    int index = 0;

    if (shapes.isEmpty()) {
      return null;
    }

    for (int i = 0; i < shapes.size(); i++) {
      if (shapes.get(i).area() > largestArea) {
        largestArea = shapes.get(i).area();
        index = i;
      }
    }
    return shapes.get(index);
  }

  static class Triangle extends Q5.Shape {
    int sideLength;

    public Triangle(String name, int sideLength) {
      super(name);
      this.sideLength = sideLength;
    }

    @Override
    public double area() {
      return Math.sqrt(3) / 4 * sideLength * sideLength;
    }

    @Override
    public double perimeter() {
      return 3 * sideLength;
    }
  }

  static void main() {
    List<Q5.Shape> shapes = List.of(new Q5.Circle("Circle", 5), new Q5.Rectangle("Rectangle" , 5, 10), new Triangle("Triangle",5));

    System.out.println("Total area: " + totalArea(shapes));
    System.out.println("Largest area: " + larget(shapes).name());
  }
}
