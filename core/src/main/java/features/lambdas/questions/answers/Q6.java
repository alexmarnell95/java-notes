package features.lambdas.questions.answers;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Q6: Capturing variables.
 *
 * A lambda can use ("capture") local variables from the surrounding method, but only if they're
 * EFFECTIVELY FINAL: never reassigned after they're first given a value, even if they aren't marked final.
 * count++ reassigns count, so it won't compile.
 *
 * Why the rule: the lambda may run later, or on another thread, after the method has returned and its
 * local variables are gone. So Java copies the VALUE into the lambda. If the variable could still change,
 * the copy and the original would disagree.
 *
 * Remember:
 * - Effectively final = assigned exactly once. You can still MUTATE the object it refers to (e.g. add to
 *   a captured list). Only reassigning the variable is banned.
 * - Fields (this.count) aren't restricted, because the lambda captures `this`, not a copy of the field.
 * - Workarounds like an AtomicInteger or a one-element array compile, but usually mean you're fighting
 *   the design. Prefer something that RETURNS the result: list.size(), stream().count(), or a plain loop.
 */
public final class Q6 {

    public static void main(String[] args) {
        List<String> items = List.of("a", "b", "c");

        int count = 0;
        // items.forEach(x -> count++);   <- compile error: count must be effectively final
        for (String item : items) {        // a plain loop is fine
            count++;
        }
        System.out.println("loop count: " + count);

        AtomicInteger counter = new AtomicInteger(); // compiles, but it's a workaround
        items.forEach(x -> counter.incrementAndGet());
        System.out.println("workaround: " + counter.get());

        System.out.println("best: " + items.size() + " (or items.stream().filter(...).count())");

        String prefix = "item-";           // effectively final: captured fine
        items.forEach(x -> System.out.print(prefix + x + " "));
        System.out.println();
    }
}
