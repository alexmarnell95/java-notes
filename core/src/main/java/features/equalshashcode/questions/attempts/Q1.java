package features.equalshashcode.questions.attempts;

public class Q1 {
  // the difference is that == compares object references (do they point to the same bit of memory
  // while an overwritten .equals() will check if the objects represent the same data
  // an un-overwritten .equals just uses Object.equals() which performs the == operation

  static void main() {
    String hello = new String("Hello");
    String goodbye = new String("Hello");

    System.out.println(hello == goodbye);
    System.out.println(hello.equals(goodbye));

  }
}
