package features.collections.questions.attempts;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Q2 {
  static long timeGets(List<Integer> list) {
    // big O cost for ArrayList is O(1) as it is indexed
    long start = System.nanoTime();

    int dump;
    for (int i = 0; i < list.size(); i++) {
      dump = list.get(i);
    }
    long stop = System.nanoTime();

    return stop - start;
  }

  static void main() {
    List<Integer> ints = new ArrayList<>();
    for (int i = 0; i < 50000; i++) {
      ints.add(i);
    }

    List<Integer> linked = new LinkedList<>();
    for (int i = 0; i < 50000; i++) {
      linked.add(i);
    }

    System.out.println(timeGets(ints));
    System.out.println(timeGets(linked));
  }
}
