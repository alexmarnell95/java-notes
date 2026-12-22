package features.reflection.examples;

import java.lang.reflect.AccessFlag;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Reflection: inspect and use classes at RUN time, without knowing them at compile time. Frameworks depend on it:
 * Spring creates your objects, JUnit finds your @Test methods, Jackson reads your fields. The price is no
 * compile-time checking, slower calls, and code that's harder to follow.
 *
 * It starts from the Class object. There's one per class (per class loader), however you get it.
 *
 *   getDeclaredXs()  everything declared in THIS class, any visibility, nothing inherited
 *   getXs()          only public, but INCLUDING inherited ones
 */
public final class ClassInfoExample {

    public abstract static class Shape implements Comparable<Shape> {
        public static final int MAX_SIDES = 100;
        private int sides;
        protected String colour;

        protected Shape(int sides, String colour) {
            this.sides = sides;
            this.colour = colour;
        }

        public int sides() {
            return sides;
        }

        private void repaint() {
            colour = "red";
        }
    }

    public static void main(String[] args) throws ClassNotFoundException {
        Class<?> a = Integer.class;                              // from the type
        Class<?> b = Integer.valueOf(5).getClass();              // from an object
        Class<?> c = Class.forName("java.lang.Integer");         // from a name: could come from a config file
        System.out.println(a == b && b == c);                    // true

        Class<?> type = Shape.class;
        System.out.println(type.getSimpleName() + ", " + type.getName()); // Shape, features.reflection.examples.ClassInfoExample$Shape
        System.out.println(type.getSuperclass().getSimpleName()); // Object
        System.out.println(type.getInterfaces()[0].getSimpleName()); // Comparable
        System.out.println(Modifier.isAbstract(type.getModifiers()) + " " + Modifier.isFinal(type.getModifiers())); // true false

        for (Field f : type.getDeclaredFields()) {
            System.out.println("field  " + words(f.accessFlags()) + " " + f.getType().getSimpleName() + " " + f.getName());
        }
        // field  public static final int MAX_SIDES
        // field  private int sides
        // field  protected String colour
        for (Constructor<?> k : type.getDeclaredConstructors()) {
            System.out.println("constructor " + Arrays.toString(k.getParameterTypes())); // constructor [int, class java.lang.String]
        }
        for (Method m : type.getDeclaredMethods()) {             // in no particular order
            System.out.println("method " + words(m.accessFlags()) + " " + m.getName() + ", " + m.getParameterCount() + " parameters");
        }
        // method public sides, 0 parameters
        // method private repaint, 0 parameters

        System.out.println(type.getDeclaredMethods().length + " declared"); // 2 declared: sides and repaint
        boolean inherited = Arrays.stream(type.getMethods()).anyMatch(m -> m.getName().equals("hashCode"));
        System.out.println(inherited);                           // true: getMethods() includes Object's
    }

    /** Access flags as the words you'd write in the source. */
    static String words(Set<AccessFlag> flags) {
        return flags.stream().map(f -> f.name().toLowerCase(Locale.ROOT)).collect(Collectors.joining(" "));
    }
}
