package features.reflection.examples;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.TreeMap;

/**
 * Declare an annotation (RUNTIME retention!), put it on methods, and find them through reflection. This is how
 * JUnit finds @Test methods. Elements look like methods, and can have a default.
 */
public final class CustomAnnotationExample {

    @Retention(RetentionPolicy.RUNTIME)       // must be RUNTIME to be visible to reflection
    @Target(ElementType.METHOD)
    @interface Scheduled {
        int everySeconds() default 60;

        String label();                       // no default, so it's required
    }

    public static class Jobs {
        @Scheduled(everySeconds = 5, label = "clean")
        public String cleanup() {
            return "cleaned";
        }

        @Scheduled(label = "report")
        public String report() {
            return "reported";
        }

        public String helper() {              // not annotated: ignored
            return "never called";
        }
    }

    /** Collect the annotated methods by label. A TreeMap, because getDeclaredMethods() has no fixed order. */
    static Map<String, Method> findJobs(Class<?> type) {
        Map<String, Method> jobs = new TreeMap<>();
        for (Method m : type.getDeclaredMethods()) {
            Scheduled s = m.getAnnotation(Scheduled.class);  // null if absent
            if (s != null) {
                jobs.put(s.label(), m);
            }
        }
        return jobs;
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Jobs target = new Jobs();
        Map<String, Method> jobs = findJobs(Jobs.class);
        for (Map.Entry<String, Method> job : jobs.entrySet()) {
            int seconds = job.getValue().getAnnotation(Scheduled.class).everySeconds();
            System.out.println(job.getKey() + " every " + seconds + "s: " + job.getValue().invoke(target));
        }
        // clean every 5s: cleaned
        // report every 60s: reported
        System.out.println(jobs.containsKey("helper"));      // false: look a job up by name before calling it
    }
}
