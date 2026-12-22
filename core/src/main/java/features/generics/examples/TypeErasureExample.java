package features.generics.examples;

import java.lang.reflect.Array;
import java.util.LinkedList;
import java.util.List;

/**
 * Type erasure: generics are checked by the compiler, then removed. At run time a List<String> is just a
 * List, and T is just Object (or its bound). So code that needs to know T at RUN TIME can't work:
 *
 *   new T()                          unexpected type (T is not a class)
 *   new T[10]                        generic array creation
 *   object instanceof List<String>   Object cannot be safely cast to List<String>
 *
 * The workaround is to pass the class in as an object (a "type token"): Class<T> does exist at run time.
 */
public final class TypeErasureExample {

    static final class Factory<T> {
        private final Class<T> type;

        Factory(Class<T> type) {
            this.type = type;
        }

        T newInstance() throws ReflectiveOperationException {
            return type.getDeclaredConstructor().newInstance();       // instead of new T()
        }

        @SuppressWarnings("unchecked")
        T[] newArray(int length) {
            return (T[]) Array.newInstance(type, length);             // instead of new T[length]
        }

        boolean isInstance(Object o) {
            return type.isInstance(o);                                // instead of o instanceof T
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        List<String> strings = new LinkedList<>();
        List<Integer> integers = new LinkedList<>();
        System.out.println(strings.getClass() == integers.getClass()); // true: one LinkedList class

        Object something = strings;
        System.out.println(something instanceof List<?>);             // true: <?> is fine, it claims nothing

        Factory<StringJoinerLike> factory = new Factory<>(StringJoinerLike.class);
        System.out.println(factory.newInstance());                    // made by reflection
        System.out.println(factory.newArray(3).getClass().getSimpleName()); // StringJoinerLike[]
        System.out.println(factory.isInstance("text"));               // false
    }

    static final class StringJoinerLike {
        @Override
        public String toString() {
            return "made by reflection";
        }
    }
}
