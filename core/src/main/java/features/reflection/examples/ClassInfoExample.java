package features.reflection.examples;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Inspect a class at runtime: name, superclass, fields and methods.
 */
public final class ClassInfoExample {

    static class Point {
        private int x;
        private int y;

        public int sum() {
            return x + y;
        }
    }

    public static void main(String[] args) {
        Class<?> type = Point.class;                          // or obj.getClass(), or Class.forName("...")
        System.out.println(type.getSimpleName() + " extends " + type.getSuperclass().getSimpleName());
        for (Field f : type.getDeclaredFields()) {            // declared = this class, any visibility
            System.out.println("field  " + f.getType() + " " + f.getName());
        }
        for (Method m : type.getDeclaredMethods()) {
            System.out.println("method " + m.getName() + Arrays.toString(m.getParameterTypes()));
        }
    }
}
