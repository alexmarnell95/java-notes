package features.reflection.questions.answers;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * Q5: Built-in annotations, retention and target.
 *
 *   @Override             compiler checks the method really overrides something.            (SOURCE)
 *   @Deprecated           marks an API you shouldn't use. forRemoval=true warns more loudly. (RUNTIME)
 *   @SuppressWarnings     silences named compiler warnings ("unchecked", "rawtypes"...).     (SOURCE)
 *   @FunctionalInterface  compiler checks there's exactly one abstract method.              (RUNTIME)
 *   @SafeVarargs          promises a generic varargs method doesn't misuse its array.       (RUNTIME)
 *
 * @Retention: how long the annotation is kept.
 *   SOURCE  - thrown away by the compiler (only the compiler, or annotation processors such as Lombok, see it)
 *   CLASS   - stored in the .class file, but not visible through reflection (the default)
 *   RUNTIME - visible through reflection at runtime: what frameworks need
 * @Target: where it may be placed: TYPE, METHOD, FIELD, PARAMETER, CONSTRUCTOR, RECORD_COMPONENT...
 *
 * Remember:
 * - A custom annotation that a framework reads at runtime MUST be @Retention(RUNTIME). Forgetting it is
 *   the classic "my annotation is ignored" bug.
 * - Annotations are only metadata. They do nothing by themselves until some code (the compiler, an
 *   annotation processor, or reflection) looks for them.
 */
public final class Q5 {

    @Retention(RetentionPolicy.SOURCE)
    @Target(ElementType.METHOD)
    @interface SourceOnly {
    }

    @Retention(RetentionPolicy.CLASS)
    @Target(ElementType.METHOD)
    @interface ClassOnly {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Visible {
    }

    static class Demo {
        @Override
        @Deprecated
        @SuppressWarnings("unused")
        @SourceOnly
        @ClassOnly
        @Visible
        public String toString() {
            return "demo";
        }
    }

    public static void main(String[] args) throws NoSuchMethodException {
        Method method = Demo.class.getDeclaredMethod("toString");
        List<String> seen = Arrays.stream(method.getAnnotations())
                .map(Annotation::annotationType)
                .map(Class::getSimpleName)
                .toList();
        System.out.println("6 annotations written; visible at runtime: " + seen); // [Deprecated, Visible]
    }
}
