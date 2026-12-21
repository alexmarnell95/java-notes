package features.generics.questions.answers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Q8: Choosing a wildcard.
 *
 * Ask what the method does with each parameter's ELEMENTS:
 * - only asks about them as Objects (null checks, size)  -> ?           countNulls(List<?>)
 * - only READS them as Ts (it produces)                  -> ? extends T  average(List<? extends Number>)
 * - only WRITES Ts into it (it consumes)                 -> ? super T    addZeros(List<? super Integer>)
 * - both reads AND writes Ts                             -> plain T      rotate(List<T>)
 * moveAll uses both kinds: from produces (extends) and to consumes (super), like copy in Q6.
 *
 * from.clear() still compiles with a wildcard. A wildcard only blocks the methods that TAKE an element,
 * like add(E), because the compiler doesn't know the exact element type. clear(), size() and remove(int)
 * don't take an element, so they all still work.
 *
 * rotate can't take a List<?>: list.add(list.remove(0)) doesn't compile. The compiler can't prove that
 * the element it removed has the right type to go back in, because each use of a List<?> could be a list
 * of anything. A named T says "it's the same type both times".
 *
 * Remember:
 * - List<?> is not List<Object>. List<Object> only accepts a List<Object>. List<?> accepts any List, and
 *   reads elements as Object.
 * - Read only: extends. Write only: super. Neither: ?. Both: T.
 * - Test with typed variables, not inline List.of(1, 2): Java infers an inline List.of to fit the
 *   parameter (a List<Number> for average(List<Number>)), which hides the problem.
 */
public final class Q8 {

    static int countNulls(List<?> list) {                    // was List<Object>
        int count = 0;
        for (Object item : list) {
            if (item == null) {
                count++;
            }
        }
        return count;
    }

    static double average(List<? extends Number> numbers) {  // was List<Number>
        if (numbers.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (Number n : numbers) {
            sum += n.doubleValue();
        }
        return sum / numbers.size();
    }

    static void addZeros(List<? super Integer> list, int count) { // was List<Integer>
        for (int i = 0; i < count; i++) {
            list.add(0);
        }
    }

    static <T> void moveAll(List<? extends T> from, List<? super T> to) { // was List<T>, List<T>
        for (T item : from) {
            to.add(item);
        }
        from.clear();                                        // fine: clear() doesn't take an element
    }

    static <T> void rotate(List<T> list) {                   // unchanged: it reads AND writes
        if (list.size() < 2) {
            return;
        }
        list.add(list.remove(0));
        // with List<?> list:  list.add(list.remove(0));     <- compile error: incompatible types:
        //                                                       Object cannot be converted to CAP#1
    }

    public static void main(String[] args) {
        List<String> names = Arrays.asList("a", null, "b", null);  // List.of doesn't allow nulls
        List<Integer> ints = List.of(1, 2, 3, 4);
        List<Double> doubles = List.of(1.5, 2.5);
        List<Integer> empty = List.of();
        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>(List.of("x"));
        List<Integer> from = new ArrayList<>(List.of(1, 2));
        List<Number> to = new ArrayList<>(List.of(0.5));
        List<String> letters = new ArrayList<>(List.of("a", "b", "c"));

        System.out.println(countNulls(names));   // 2
        System.out.println(average(ints));       // 2.5
        System.out.println(average(doubles));    // 2.0
        System.out.println(average(empty));      // 0.0
        addZeros(numbers, 2);
        addZeros(objects, 1);
        System.out.println(numbers + " " + objects);  // [0, 0] [x, 0]
        moveAll(from, to);
        System.out.println(to + " " + from);          // [0.5, 1, 2] []
        rotate(letters);
        System.out.println(letters);                  // [b, c, a]
    }
}
