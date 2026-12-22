package features.collections.questions.attempts;

import java.util.*;

public class Q3 {
  static private void addFruit(Set<String> set) {
    List<String> fruit = new ArrayList<>(List.of("apple", "cherry", "banana", "apple"));
    for (int i = 0; i < fruit.size(); i++) {
      set.add(fruit.get(i));
    }
  }

  static void main() {

    Set<String> set1 = new HashSet<>(); // no ordering
    addFruit(set1);
    System.out.println(set1);

    Set<String> set2 = new LinkedHashSet<>(); // insertion order
    addFruit(set2);
    System.out.println(set2);

    Set<String> set3 = new TreeSet<>(); // sorted ordering
    addFruit(set3);
    System.out.println(set3);

  }
}
