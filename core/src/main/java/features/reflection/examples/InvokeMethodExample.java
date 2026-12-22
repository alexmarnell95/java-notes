package features.reflection.examples;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Create an object and call methods, all by name. Look up constructors and methods by their exact PARAMETER types:
 * int.class and Integer.class are different.
 *
 * If the method itself throws, invoke() wraps it in an InvocationTargetException: the real exception is
 * getCause(). Other exceptions mean the CALL was wrong: NoSuchMethodException, IllegalAccessException (not
 * public), IllegalArgumentException (wrong arguments).
 */
public final class InvokeMethodExample {

    public static class Greeter {
        private final String word;

        public Greeter(String word) {
            this.word = word;
        }

        public String greet(String name, int times) {
            return (word + " " + name + " ").repeat(times).trim();     // repeat throws if times is negative
        }

        public static String version() {
            return "v1";
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Class<?> type = Class.forName("features.reflection.examples.InvokeMethodExample$Greeter"); // $ for a nested class
        Object greeter = type.getConstructor(String.class).newInstance("Hi");  // new Greeter("Hi")

        Method greet = type.getMethod("greet", String.class, int.class);
        Object result = greet.invoke(greeter, "Ann", 2);               // greeter.greet("Ann", 2): returns an Object
        System.out.println(result);                                    // Hi Ann Hi Ann

        System.out.println(type.getMethod("version").invoke(null));    // v1: static, so there's no object

        try {
            greet.invoke(greeter, "Ann", -1);
        } catch (InvocationTargetException e) {
            System.out.println(e.getCause());                          // java.lang.IllegalArgumentException: count is negative: -1
        }
        try {
            type.getMethod("goodbye");
        } catch (NoSuchMethodException e) {
            System.out.println("no such method");                      // no such method
        }
    }
}
