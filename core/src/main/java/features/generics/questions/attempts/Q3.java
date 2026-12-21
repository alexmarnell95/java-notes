package features.generics.questions.attempts;

import com.sun.tools.javac.Main;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Q3 {
  public static <T> T firstOrDefault(List<T> list, T defaultValue) {
    if (list.isEmpty()) {
      return defaultValue;
    } else {
      return  list.getFirst();
    }
  }

  public static <T> void swap(T[] array, int i, int j) {
    T var1 = array[i];
    array[i] = array[j];
    array[j] = var1;
  }

  public static <A, B>  Q2.Pair<A, B> pairOf(A a, B b) {
    return new Q2.Pair<>(a, b);
  }

  static void main() {
    List<String> strings = List.of("Hello", "world");
    String first = firstOrDefault(strings, "default");
    System.out.println(first);

    List<Integer> ints = new ArrayList<>();
    int temp = firstOrDefault(ints, 0);
    System.out.println(temp);

    Integer[] integers = {1, 2};
    swap(integers, 0,1);
    System.out.println(Arrays.toString(integers));

    String name = "Alex";
    int age = 31;
    Q2.Pair<String, Integer> pair = pairOf(name, age);
    System.out.println(pair);
  }
}
