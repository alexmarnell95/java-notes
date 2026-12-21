package features.generics.questions.attempts;

import java.util.List;

public class Q5 {
  public static double sum(List<? extends Number> numbers) {
    double total = 0;
    for (int i = 0; i < numbers.size(); i++) {
      total += numbers.get(i).doubleValue();
    }
    return total;
  }

  static void main() {
    List<Integer> ints = List.of(1,2,3);
    List<Double> doubles = List.of(1.0,2.0,3.0);
    List<Number> nums = List.of(1.0,2.0,3.0);

    System.out.println(sum(ints));
    System.out.println(sum(doubles));
    System.out.println(sum(nums));
  }
}
