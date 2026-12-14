package features.reflection.questions.answers;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Q1: The Class object.
 *
 * REFLECTION: examining and using classes, fields, methods and annotations AT RUNTIME, by name, without
 * knowing them at compile time. Frameworks are built on it: Spring (dependency injection), JUnit
 * (finding @Test methods), Jackson (JSON mapping), Hibernate (entities), and serialisation.
 *
 * Remember:
 * - Three ways to get a Class: String.class (a literal), obj.getClass() (the runtime type),
 *   Class.forName("java.lang.String") (by name; throws ClassNotFoundException).
 * - There's exactly one Class object per class (per class loader), so == works for comparing them.
 * - Reflection is slower than direct calls, bypasses compile-time checks, and makes refactoring
 *   riskier, because renaming a method won't update a string containing its name. Use it for
 *   frameworks and tools, not everyday code.
 */
public final class Q1 {

    public static void main(String[] args) throws ClassNotFoundException {
        Class<?> a = String.class;
        Class<?> b = "hello".getClass();
        Class<?> c = Class.forName("java.lang.String");
        System.out.println("all the same object: " + (a == b && b == c));

        Class<?> list = ArrayList.class;
        int mods = list.getModifiers();
        System.out.println("simple name: " + list.getSimpleName());
        System.out.println("full name:   " + list.getName());
        System.out.println("superclass:  " + list.getSuperclass().getSimpleName());
        System.out.println("interfaces:  " + Arrays.stream(list.getInterfaces()).map(Class::getSimpleName).toList());
        System.out.println("public=" + Modifier.isPublic(mods) + " final=" + Modifier.isFinal(mods) + " abstract=" + Modifier.isAbstract(mods));
    }
}
