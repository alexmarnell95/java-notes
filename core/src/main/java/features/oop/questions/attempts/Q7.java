package features.oop.questions.attempts;

public  class Q7 {
  public static void print(Q5.Shape shape) {
    System.out.println("Printing a " + shape.name());
  }

  public static void print(Q5.Circle circle) {
    System.out.println("Printing a " + circle.name());
  }

  static void main() {
    Q5.Shape shape = new Q5.Circle("Circle", 5);
    Q5.Circle circle = new Q5.Circle("Circle 2", 10);

    print(shape);
    print(circle);
    System.out.println(shape.area());
  }
}
