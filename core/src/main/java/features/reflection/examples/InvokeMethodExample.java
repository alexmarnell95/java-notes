package features.reflection.examples;

import java.lang.reflect.Method;

/**
 * Create an object and call a method, both by name.
 */
public final class InvokeMethodExample {

    public static class Greeter {
        public String greet(String name) {
            return "Hello, " + name;
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Class<?> type = Class.forName("features.reflection.examples.InvokeMethodExample$Greeter");
        Object greeter = type.getConstructor().newInstance();          // new Greeter()
        Method greet = type.getMethod("greet", String.class);          // look up by name + parameter types
        Object result = greet.invoke(greeter, "reflection");           // greeter.greet("reflection")
        System.out.println(result);
    }
}
