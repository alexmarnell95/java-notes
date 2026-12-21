package features.generics.questions.attempts;

import java.util.ArrayList;
import java.util.List;

public class Q1 {
  static void main() {
    List list = new ArrayList();
    list.add(new String("Hello world"));
    list.add(new Integer(1));

    // the above raw list stores Objects, so reading back out things will need to be cast.
    // any errors will only be identified at runtime.
    // By using generics we identify errors at compile time and remove the casts
    // never use raw lists, it's a very old feature.

    List<String> strings = new ArrayList<>();
    strings.add("Hello");
//    strings.add(new Integer(1)); // -< not allowed
  }
}
