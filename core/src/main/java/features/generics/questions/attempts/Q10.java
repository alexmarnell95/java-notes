package features.generics.questions.attempts;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

public class Q10 {
  static final class Container<T> {
    private final Class<T> type;

    Container(Class<T> type) {
      this.type = type;
    }

    T create() throws ReflectiveOperationException {
      // return new T() <- this doesn't work ERASURE removes the generic type, so at runtime it doesn't know what this is
      return type.getDeclaredConstructor().newInstance();
    }

    @SuppressWarnings("unchecked")
    T[] createArray(int size) {
      // return new T[size] <- again doesn't work because of erasure
      return (T[]) Array.newInstance(type, size);
    }
  }

  static void main() throws ReflectiveOperationException {
    Container<StringBuilder> container = new Container<>(StringBuilder.class);
    StringBuilder sb = container.create();
    StringBuilder[] array = container.createArray(5);
    System.out.println(sb.getClass().getSimpleName() + " and an array of " + array.length);


    // below shows how the type erasure works.
    // at runtime, the twos List<T> objects just become List, so the classes match
    List<String> strings = new ArrayList<>();
    List<Integer> integers = new ArrayList<>();
    System.out.println("same class at runtime: " + (strings.getClass() == integers.getClass())); // true
    System.out.println("instanceof List<?>: " + (strings instanceof List<?>));                // allowed
  }

}
