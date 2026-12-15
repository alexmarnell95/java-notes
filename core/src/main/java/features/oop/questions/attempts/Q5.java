package features.oop.questions.attempts;

public class Q5 {
  abstract static class Shape {
    private String name;


    public Shape(String name){
      this.name = name;
    }

    public abstract double area();

    public abstract double perimeter();

    public String name() {
      return name;
    }

    public void describe() {
      System.out.println(name + ": area " + area() + " perimeter " + perimeter());
    }
  }

  static class Circle extends Shape {
    int radius;

    public Circle(String name, int radius) {
      super(name);
      this.radius = radius;
    }

    @Override
    public double area() {
      return Math.PI * radius * radius;
    }

    @Override
    public double perimeter() {
      return 2 * Math.PI * radius;
    }
  }

  static class Rectangle extends Shape {
    int length;
    int width;

    public Rectangle(String name, int length, int width) {
      super(name);
      this.length = length;
      this.width = width;
    }

    @Override
    public double area() {
      return length * width;
    }

    @Override
    public double perimeter() {
      return (2 * length) + (2 * width);
    }
  }

  static void main() {
    Circle circle = new Circle("Circle", 5);
    circle.describe();

    Rectangle rectangle = new Rectangle("Rectangle", 5, 10);
    rectangle.describe();
  }
}
