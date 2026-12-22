package features.modernjava.examples;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * _ (Java 22+): a variable or pattern part you must write, but don't need. It's better than a name like
 * `ignored` because it tells the reader it's unused on purpose, the compiler stops you using it by accident,
 * you can have several in the same place, and tools don't warn about it.
 */
public final class UnnamedVariablesExample {

    record Rgb(int red, int green, int blue) {
    }

    static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException _) {               // the exception's details don't matter
            return false;
        }
    }

    static int greenOf(Object colour) {
        return colour instanceof Rgb(_, int green, _) ? green : -1;  // two unused parts
    }

    public static void main(String[] args) {
        System.out.println(isInteger("12") + " " + isInteger("x"));  // true false
        System.out.println(greenOf(new Rgb(1, 2, 3)) + " " + greenOf("red")); // 2 -1

        Map<String, Integer> stock = new TreeMap<>(Map.of("a", 1, "b", 2));
        stock.replaceAll((_, count) -> count * 10);       // an unused lambda parameter
        System.out.println(stock);                        // {a=10, b=20}

        int laps = 0;
        for (var _ : List.of("x", "y", "z")) {            // an unused loop variable
            laps++;
        }
        System.out.println(laps);                         // 3
    }
}
