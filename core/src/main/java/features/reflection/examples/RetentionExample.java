package features.reflection.examples;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotations are labels: they do nothing until something reads them.
 *
 *   @Override              checked by the compiler: this must really override something
 *   @Deprecated            don't use this any more: callers get a warning
 *   @SuppressWarnings      don't warn me about this here
 *   @FunctionalInterface   checked: exactly one abstract method
 *   @SafeVarargs           I promise this generic varargs method is safe
 *
 * @Retention: how long the annotation is kept.
 *   SOURCE   thrown away by the compiler (@Override, @SuppressWarnings)
 *   CLASS    in the .class file, but not visible to reflection. This is the default!
 *   RUNTIME  visible to reflection (@Deprecated, @FunctionalInterface, and anything a framework reads)
 *
 * @Target: where it may be used (TYPE, METHOD, FIELD, PARAMETER, CONSTRUCTOR...).
 */
public final class RetentionExample {

    @Retention(RetentionPolicy.SOURCE)
    @interface Todo {
    }

    @interface Reviewed {                                // no @Retention, so CLASS
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})      // classes and methods only
    @interface Owner {
        String value();                                  // called "value", so you can write @Owner("...")
    }

    @Todo
    @Reviewed
    @Owner("payments team")
    @FunctionalInterface
    interface Charge {
        void pay();
    }

    public static void main(String[] args) {
        for (Annotation annotation : Charge.class.getAnnotations()) {
            System.out.println(annotation.annotationType().getSimpleName());
        }
        // Owner
        // FunctionalInterface
        System.out.println(Charge.class.isAnnotationPresent(Reviewed.class)); // false: it isn't RUNTIME
        System.out.println(Charge.class.getAnnotation(Owner.class).value());  // payments team
    }
}
