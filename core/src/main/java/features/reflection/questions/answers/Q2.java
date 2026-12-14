package features.reflection.questions.answers;

import java.lang.reflect.AccessFlag;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Q2: Fields, methods and constructors.
 *
 * getMethods():         PUBLIC methods only, INCLUDING inherited ones (from Object too).
 * getDeclaredMethods(): ALL methods declared in THIS class (any visibility), NOT inherited ones.
 * The same pattern applies to getFields/getDeclaredFields and getConstructors/getDeclaredConstructors.
 *
 * Remember:
 * - "Declared" = this class only, any visibility. Without "Declared" = public only, including inherited.
 * - To see private members of superclasses, walk up with getSuperclass() and call getDeclared... on each.
 * - The order of the returned arrays is NOT guaranteed. Sort them if order matters.
 * - member.accessFlags() (Java 20+) gives the modifiers as a Set of AccessFlag (PRIVATE, FINAL...).
 *   The older Modifier.toString(getModifiers()) is deprecated.
 */
public final class Q2 {

    public static class Person {
        private final String name;
        private int age;
        public static int created;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
            created++;
        }

        private Person() {
            this("anonymous", 0);
        }

        public String greet(String other) {
            return "Hi " + other + ", I'm " + name;
        }

        public int getAge() {
            return age;
        }

        private void birthday() {
            age++;
        }

        public static String species() {
            return "human";
        }
    }

    static String mods(Set<AccessFlag> flags) {
        return flags.stream()
                .sorted(Comparator.comparingInt(AccessFlag::mask))
                .map(f -> f.name().toLowerCase())
                .collect(Collectors.joining(" "));
    }

    public static void main(String[] args) {
        Class<Person> type = Person.class;
        System.out.println("declared fields:");
        for (Field f : type.getDeclaredFields()) {
            System.out.println("  " + mods(f.accessFlags()) + " " + f.getType().getSimpleName() + " " + f.getName());
        }
        System.out.println("declared methods:");
        Arrays.stream(type.getDeclaredMethods())
                .map(m -> "  " + mods(m.accessFlags()) + " " + m.getReturnType().getSimpleName() + " " + m.getName()
                        + Arrays.stream(m.getParameterTypes()).map(Class::getSimpleName).collect(Collectors.joining(", ", "(", ")")))
                .sorted()
                .forEach(System.out::println);
        System.out.println("constructors:");
        for (Constructor<?> c : type.getDeclaredConstructors()) {
            System.out.println("  " + mods(c.accessFlags()) + " " + c.getParameterCount() + " parameters");
        }
        System.out.println("getMethods() count (public, incl. Object's): " + type.getMethods().length);
        System.out.println("getDeclaredMethods() count:                  " + type.getDeclaredMethods().length);
    }
}
