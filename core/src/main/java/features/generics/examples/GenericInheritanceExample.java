package features.generics.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * A subclass of a generic class can:
 *   keep T    class Named<T> extends Stack<T>               the user still chooses
 *   fix T     class WordStack extends Stack<String>         no type parameter left
 *   narrow T  class Numbers<N extends Number> extends ...   the user chooses, within limits
 *
 * Subtyping follows the class, not the type argument: WordStack IS-A Stack<String>, and a Numbers<Integer>
 * IS-A Stack<Integer>, but neither is a Stack<Object> or Stack<Number>.
 *
 * Never extend the raw type (extends Stack): inherited methods lose their types and return Object, so
 * push(String) would no longer override push(T), which becomes push(Object).
 */
public final class GenericInheritanceExample {

    static class Stack<T> {
        private final List<T> items = new ArrayList<>();

        void push(T item) {
            items.add(item);
        }

        T peek() {
            return items.get(items.size() - 1);
        }

        List<T> items() {
            return items;
        }
    }

    static final class Named<T> extends Stack<T> {                    // keeps T
        final String name;

        Named(String name) {
            this.name = name;
        }
    }

    static final class WordStack extends Stack<String> {              // fixes T
        @Override
        void push(String word) {                                      // T has become String
            super.push(word.toLowerCase());
        }

        char lastLetter() {
            return peek().charAt(peek().length() - 1);                // peek() returns String: no cast
        }
    }

    static final class Numbers<N extends Number> extends Stack<N> {   // narrows T
        double max() {
            double max = Double.NEGATIVE_INFINITY;
            for (N n : items()) {
                max = Math.max(max, n.doubleValue());                 // allowed: N is a Number
            }
            return max;
        }
    }

    public static void main(String[] args) {
        Named<Integer> named = new Named<>("ids");
        named.push(7);
        System.out.println(named.name + " " + named.peek());          // ids 7

        WordStack words = new WordStack();
        words.push("HELLO");
        System.out.println(words.peek() + " " + words.lastLetter());  // hello o

        Numbers<Integer> numbers = new Numbers<>();
        numbers.push(3);
        numbers.push(9);
        System.out.println(numbers.max());                            // 9.0

        Stack<String> ok1 = words;
        Stack<Integer> ok2 = numbers;
        Stack<? extends Number> ok3 = numbers;                        // a wildcard accepts any Number type
        // Stack<Number> no1 = numbers;     <- Numbers<Integer> cannot be converted to Stack<Number>
        // Numbers<String> no2;             <- type argument String is not within bounds of type-variable N
        System.out.println(ok1.peek() + ok2.peek() + ok3.peek());     // hello99
    }
}
