package features.equalshashcode.questions.attempts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Q8 {
  record Version (int major, int minor, int patch) implements Comparable<Version> {

    public static Version parse(String version) {
      String[] versions = version.split("\\.");
      return new Version(Integer.parseInt(versions[0]), Integer.parseInt(versions[1]), Integer.parseInt(versions[2]));
    }

    @Override
    public int compareTo(Version o) {
      int result = Integer.compare(major, o.major);
      if (result != 0) {
        return result;
      }
      result = Integer.compare(minor, o.minor);
      if (result != 0) {
        return result;
      }
      return Integer.compare(patch, o.patch);
    }
  }

  static void main() {
    List<String> texts = List.of("1.10.0", "1.2.0", "1.2.10", "1.2.9");

    List<Version> versions = new ArrayList<>();
    for (int i = 0; i < texts.size(); i++) {
      versions.add(Version.parse(texts.get(i)));
    }
    System.out.println("Unsorted versions" + versions);

    Collections.sort(versions);

    System.out.println("Sorted versions: " + versions);

    List<String> asStrings = new ArrayList<>(texts);
    Collections.sort(asStrings);
    System.out.println(asStrings);

  }
}

// as versions: [1.2.0, 1.2.9, 1.2.10, 1.10.0]
// as strings:  [1.10.0, 1.2.0, 1.2.10, 1.2.9]