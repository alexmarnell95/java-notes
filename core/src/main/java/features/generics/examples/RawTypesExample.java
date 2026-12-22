package features.generics.examples;

import java.util.HashMap;
import java.util.Map;

/**
 * Why generics exist: they move type mistakes from run time to compile time, and remove casts.
 * A raw type (List with no <...>) turns the checking off. It only exists for code older than Java 5.
 */
public final class RawTypesExample {

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void rawMap() {
        Map ages = new HashMap();
        ages.put("Ann", 31);
        ages.put("Ben", "twenty");                       // wrong, but it compiles
        int ann = (Integer) ages.get("Ann");             // every read needs a cast
        System.out.println(ann);                         // 31
        try {
            int ben = (Integer) ages.get("Ben");         // fails HERE, far from the line with the mistake
            System.out.println(ben);
        } catch (ClassCastException e) {
            System.out.println("ClassCastException");    // ClassCastException
        }
    }

    static void typedMap() {
        Map<String, Integer> ages = new HashMap<>();
        ages.put("Ann", 31);
        // ages.put("Ben", "twenty");                    <- compile error: String cannot be converted to Integer
        int ann = ages.get("Ann");                       // no cast
        System.out.println(ann);                         // 31
    }

    public static void main(String[] args) {
        rawMap();
        typedMap();
    }
}
