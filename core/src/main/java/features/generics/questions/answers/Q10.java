package features.generics.questions.answers;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

/**
 * Q10: Type erasure.
 *
 * Generics exist only at COMPILE time. The compiler checks the types and inserts casts, then ERASES the
 * type parameters. At runtime, a List<String> and a List<Integer> are both just List, and T becomes
 * Object (or its bound). So anything that needs to know T at runtime doesn't work:
 * - new T()               : the runtime doesn't know what T is
 * - new T[10]             : same reason
 * - x instanceof List<String> : the <String> part isn't there at runtime (instanceof List<?> is fine)
 * - overloading foo(List<String>) and foo(List<Integer>) : both erase to foo(List), so they clash
 *
 * Workaround: pass a Class<T> object (a "type token"). It exists at runtime, so it can create instances
 * and arrays.
 *
 * Remember:
 * - Erasure keeps generics compatible with pre-generics code. The cost is that you can't ask about T at
 *   runtime.
 * - "unchecked" warnings mean the compiler can't verify a cast because of erasure. Don't just suppress
 *   them: make sure the cast really is safe first.
 */
public final class Q10 {

    static final class Container<T> {
        private final Class<T> type;

        Container(Class<T> type) {
            this.type = type;
        }

        T create() throws ReflectiveOperationException {
            // return new T();                       <- doesn't compile
            return type.getDeclaredConstructor().newInstance();
        }

        @SuppressWarnings("unchecked") // safe: Array.newInstance(type, n) really does create a T[]
        T[] createArray(int size) {
            // return new T[size];                   <- doesn't compile
            return (T[]) Array.newInstance(type, size);
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Container<StringBuilder> container = new Container<>(StringBuilder.class);
        StringBuilder sb = container.create();
        StringBuilder[] array = container.createArray(3);
        System.out.println("created " + sb.getClass().getSimpleName() + " and an array of " + array.length);

        List<String> strings = new ArrayList<>();
        List<Integer> integers = new ArrayList<>();
        System.out.println("same class at runtime: " + (strings.getClass() == integers.getClass())); // true
        System.out.println("instanceof List<?>: " + (strings instanceof List<?>));                // allowed
    }
}
