package features.collections.questions.attempts;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;

public class Q6 {
  static void main() {
    List<Integer> numbers = new ArrayList<>(List.of(1,2,3,4,5,6));

//    try {
//      for (Integer num : numbers) {
//        if (num % 2 == 0) {
//          numbers.remove(num);
//        }
//      }
//    } catch (ConcurrentModificationException e) {
//      e.printStackTrace();
//    }

    Iterator<Integer> it = numbers.iterator();
    while(it.hasNext()) {
      if (it.next() % 2 == 0) {
        it.remove();
      }
    }

    System.out.println(numbers);

    numbers = new ArrayList<>(List.of(1,2,3,4,5,6));
    numbers.removeIf(num -> num % 2 == 0);
    System.out.println(numbers);
  }
}
