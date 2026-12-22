package features.modernjava.examples;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * var: local variable type inference. Still statically typed: the type is fixed at compile time.
 *
 * Where it works: local variables with an initialiser, for and for-each variables, try-with-resources, and
 * lambda parameters. Where it doesn't:
 *   var x;                      cannot infer type: no initialiser
 *   var x = null;               cannot infer type: null has no useful type
 *   var f = () -> 1;            a lambda needs a target type
 *   private var count = 0;      not allowed on fields, parameters or return types
 *
 * Use it when the right-hand side makes the type obvious. Avoid it when it hides something.
 */
public final class VarExample {

    static Map<String, Integer> load() {
        return Map.of("a", 1);
    }

    public static void main(String[] args) {
        var message = "hello";                           // String
        var numbers = new ArrayList<Integer>();          // ArrayList<Integer>: put the type on the right
        var lookup = new HashMap<String, List<String>>(); // saves repeating a long type
        numbers.add(1);
        lookup.put("k", List.of("v"));

        for (var entry : lookup.entrySet()) {            // Map.Entry<String, List<String>>
            System.out.println(entry.getKey() + entry.getValue().get(0)); // kv
        }
        System.out.println(message + numbers);           // hello[1]
        // message = 5;                                  <- compile error: message is a String

        var data = load();                               // unclear: data of what type?
        Map<String, Integer> scores = load();            // better here
        System.out.println(data.equals(scores));         // true

        var trap = new ArrayList<>();                    // ArrayList<Object>! Nothing says what's in it
        trap.add("anything");
        System.out.println(trap.size());                 // 1
    }
}
