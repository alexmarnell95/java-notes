package features.reflection.examples;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

/**
 * Declare an annotation (RUNTIME retention!), put it on methods, and find them through reflection.
 */
public final class CustomAnnotationExample {

    @Retention(RetentionPolicy.RUNTIME)       // must be RUNTIME to be visible to reflection
    @Target(ElementType.METHOD)
    @interface Scheduled {
        int everySeconds() default 60;
    }

    static class Jobs {
        @Scheduled(everySeconds = 5)
        public void cleanup() {
        }

        @Scheduled
        public void report() {
        }

        public void helper() {
        }
    }

    public static void main(String[] args) {
        for (Method m : Jobs.class.getDeclaredMethods()) {
            Scheduled s = m.getAnnotation(Scheduled.class);  // null if absent
            if (s != null) {
                System.out.println(m.getName() + " runs every " + s.everySeconds() + "s");
            }
        }
    }
}
