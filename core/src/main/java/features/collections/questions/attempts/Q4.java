package features.collections.questions.attempts;

import java.util.HashMap;
import java.util.Map;

public class Q4 {
  static void main() {
    String sentence = "the cat and the hat and the bat";
    String[] words = sentence.split(" ");

    Map<String, Integer> counts = new HashMap<>();
    for (int i = 0; i < words.length; i++) {
      counts.put(words[i], counts.getOrDefault(words[i], 0) + 1);
    }

    Map<String, Integer> merged = new HashMap<>();
    for (int i = 0; i < words.length; i++) {
      merged.merge(words[i], 1, Integer::sum);
    }

    for (Map.Entry<String, Integer> entry : merged.entrySet()) {
      System.out.println(entry.getKey() + " " + entry.getValue());
    }

    for (Map.Entry<String, Integer> entry : counts.entrySet()) {
      System.out.println(entry.getKey() + " " + entry.getValue());
    }

    System.out.println("Same results: " + counts.equals(merged));
  }
}
