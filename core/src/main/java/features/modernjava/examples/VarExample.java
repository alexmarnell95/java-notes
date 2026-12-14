package features.modernjava.examples;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * var: local variable type inference. Still statically typed: the type is fixed at compile time.
 */
public final class VarExample {

    public static void main(String[] args) {
        var message = "hello";                           // String
        var numbers = new ArrayList<Integer>();          // ArrayList<Integer>
        var lookup = new HashMap<String, List<String>>();
        numbers.add(1);
        lookup.put("k", List.of("v"));
        for (var n : numbers) {                          // Integer
            System.out.println(message + " " + n + " " + lookup);
        }
        // message = 5;                                  <- compile error: message is a String
    }
}
