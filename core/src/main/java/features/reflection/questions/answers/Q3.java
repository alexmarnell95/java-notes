package features.reflection.questions.answers;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Q3: Creating objects and calling methods.
 *
 * Look up a Constructor or Method by its PARAMETER TYPES, then call newInstance(args) or
 * invoke(target, args). For a static method, pass null as the target.
 *
 * If the called method throws, reflection wraps the exception in an InvocationTargetException. The real
 * exception is getCause() (or getTargetException()).
 *
 * Remember:
 * - getMethod("name", String.class) needs the exact parameter types, because there could be overloads.
 * - Primitive parameter types are int.class, boolean.class... (not Integer.class).
 * - invoke returns Object, so you need a cast. Primitive results come back boxed.
 * - Reflection throws a family of checked ReflectiveOperationExceptions: ClassNotFound, NoSuchMethod,
 *   IllegalAccess, InvocationTarget, Instantiation.
 */
public final class Q3 {

    public static class Calculator {
        public int divide(int a, int b) {
            return a / b;
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Class<?> type = Class.forName("features.reflection.questions.answers.Q2$Person"); // nested class: $ in the binary name
        Constructor<?> constructor = type.getConstructor(String.class, int.class);
        Object person = constructor.newInstance("Alice", 30);

        Method greet = type.getMethod("greet", String.class);
        System.out.println(greet.invoke(person, "Bob"));

        Method species = type.getMethod("species");
        System.out.println("static: " + species.invoke(null));

        Object calc = Calculator.class.getConstructor().newInstance();
        Method divide = Calculator.class.getMethod("divide", int.class, int.class);
        System.out.println("10 / 2 = " + divide.invoke(calc, 10, 2));
        try {
            divide.invoke(calc, 1, 0);
        } catch (InvocationTargetException e) {
            System.out.println("wrapped: " + e.getClass().getSimpleName() + ", real cause: " + e.getCause());
        }
    }
}
