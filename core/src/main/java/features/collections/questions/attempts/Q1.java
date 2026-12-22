package features.collections.questions.attempts;

import java.util.*;

public class Q1 {
  static void main() {
    List<String> strings = List.of("Hello", "World");
    Set<String> set = Set.of("Cat", "Dog");
    Map<String, String> map = Map.of(
        "Cat", "meow",
        "Dog", "Woof");
    Queue<String> queue = new ArrayDeque<>(List.of("First", "Second"));

    System.out.println(strings);
    System.out.println(set);
    System.out.println(map);
    System.out.println(queue);
  }
}
