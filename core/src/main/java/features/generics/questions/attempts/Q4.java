package features.generics.questions.attempts;

import java.util.ArrayList;
import java.util.List;

public class Q4 {
  static <T extends Comparable<T>> T max(List<T> list) {
    if (list.isEmpty()) {
      throw new IllegalArgumentException("Empty list");
    }

    T max = list.get(0);
    for (int i = 0; i < list.size(); i++) {
      if (list.get(i).compareTo(max) > 0) {
        max = list.get(i);
      }
    }
    return max;
  }

  static void main() {
    String hello = "Hello";
    String world = "World";
    List<String> words = new ArrayList<>();
    words.add(hello);

    words.add(world);

    String max = max(words);
    System.out.println(max);
  }
}
