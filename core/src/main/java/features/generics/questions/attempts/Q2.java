package features.generics.questions.attempts;

public class Q2 {
  static class Box<T> {
    private T value;

    Box(T value) {
      this.value = value;
    }

    T get() {
      return value;
    }

    void set(T value) {
      this.value = value;
    }
  }

  record Pair<A, B>(A first, B second) {}

  static void main() {
    Box<String> stringBox = new Box<>("Hello");
    Box<Integer> integerBox = new Box<>(1);

    Pair<String, Integer> pair = new Pair<>("Hello", 1);
  }
}
