package features.modernjava.questions.answers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Q1: var.
 *
 * var lets the compiler infer a LOCAL variable's type from its initialiser. The variable is still
 * statically typed: var list = new ArrayList<String>() is an ArrayList<String> for ever.
 *
 * Allowed: local variables that have an initialiser, for-loop variables, try-with-resources, lambda parameters.
 * Not allowed: fields, method parameters, return types, `var x;` with no initialiser, `var x = null;`,
 * and array initialisers like `var a = {1, 2}`.
 *
 * Remember:
 * - Use var when the type is OBVIOUS from the right-hand side (new Foo(), a literal, a well-named
 *   factory). It removes repetition such as Map<String, List<Integer>> m = new HashMap<String, List<Integer>>().
 * - Avoid it when the right-hand side hides the type: var result = service.process(data); What is result?
 * - var with the diamond gives you Object type arguments: var list = new ArrayList<>(); is an
 *   ArrayList<Object>. Write the type argument explicitly.
 */
public final class Q1 {

    static List<Integer> process() {
        return List.of(1, 2, 3);
    }

    public static void main(String[] args) {
        var names = new ArrayList<String>();                     // clearly ArrayList<String>
        var counts = new HashMap<String, List<Integer>>();       // saves a lot of repetition
        names.add("alice");
        counts.put("alice", List.of(1, 2));

        for (var entry : counts.entrySet()) {                    // Map.Entry<String, List<Integer>>
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }

        var result = process();                                  // harder to read: what type is result?
        Map<String, Integer> explicit = Map.of("x", result.size()); // sometimes the explicit type is clearer
        System.out.println(names + " " + explicit);
    }
}
