package features.generics.questions.attempts;

import java.util.ArrayList;
import java.util.List;

public class Q6 {
  static void addNumbers(List<? super Integer> list) {
    list.add(1);
    list.add(2);
    list.add(3);
  }

  static <T> void copy(List<? super T> destination, List<? extends T> source) {
    for (int i = 0; i < source.size(); i++) {
      destination.add(source.get(i));
    }
  }

  static void main() {
    List<Integer> ints = new ArrayList<>();
    List<Number> nums = new ArrayList<>();
    List<Object> objects = new ArrayList<>();

    addNumbers(ints);
    addNumbers(nums);
    addNumbers(objects);

    System.out.println(ints);
    System.out.println(nums);
    System.out.println(objects);

    List<Number> destination = new ArrayList<>(List.of(1));
    copy(destination, List.of(2 ,3));
    System.out.println(destination);

  }
}
