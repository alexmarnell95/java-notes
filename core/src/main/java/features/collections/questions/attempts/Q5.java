package features.collections.questions.attempts;

import java.util.*;

public class Q5 {
  static Map<String, Integer> count(Map<String, Integer> target, String text) {
    String[] words = text.split(" ");
    for (int i = 0; i < words.length; i++) {
      target.merge(words[i], 1, Integer::sum);
    }
    return target;
  }

  static void print(Map<String, Integer> map) {
    System.out.println(map.getClass());
    for (Map.Entry<String, Integer> entry: map.entrySet()) {
      System.out.println(entry.getKey() + " " + entry.getValue());
    }
  }

  static void main() {
    String text = "the cat and the hat and the bat";
     Map<String, Integer> hash = new HashMap<>();
     Map<String, Integer> linked = new LinkedHashMap<>();
     Map<String, Integer> tree = new TreeMap<>();

     count(hash, text);
     count(linked, text);
     count(tree, text);

     print(hash);
     print(linked);
     print(tree);

     TreeMap<Integer, String> grades = new TreeMap<>();
     grades.put(0, "F");
     grades.put(50, "C");
     grades.put(70, "B");
     grades.put(85, "A");

     List<Integer> scores = List.of(42, 50, 77, 99);

    for (int i = 0; i < scores.size(); i++) {
      System.out.println(grades.floorEntry(scores.get(i)).getValue());
    }

  }
}
