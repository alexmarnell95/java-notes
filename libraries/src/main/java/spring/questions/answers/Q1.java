package spring.questions.answers;

import java.util.Arrays;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Q1: IoC, dependency injection and the application context.
 *
 * INVERSION OF CONTROL (IoC): your classes don't create or find their own collaborators. Something else,
 * the CONTAINER, creates the objects and connects them. Control of "who makes what" is inverted.
 * DEPENDENCY INJECTION (DI): the way IoC is done here. Each object receives what it needs, usually
 * through its constructor, instead of calling `new` itself (reflection Q8 built a tiny version).
 * BEAN: an object created and managed by Spring.
 * APPLICATION CONTEXT: Spring's container. It reads your configuration, creates the beans, injects their
 * dependencies, and manages their lifecycle until close().
 *
 * Remember:
 * - Beans are SINGLETONS by default: one instance per context, shared by everyone (Q4 shows other scopes).
 * - AnnotationConfigApplicationContext is plain Spring configured by annotations. Spring Boot
 *   creates one for you (Q10).
 * - Close the context (try-with-resources), so beans can clean up (Q5).
 */
public final class Q1 {

    static final class Greeter {
        String greet(String name) {
            return "Hello, " + name;
        }
    }

    @Configuration
    static class AppConfig {
        @Bean
        Greeter greeter() {
            return new Greeter();            // Spring calls this once and keeps the result
        }
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            Greeter greeter = context.getBean(Greeter.class);
            System.out.println(greeter.greet("Spring"));                                   // Hello, Spring
            System.out.println("same instance: " + (greeter == context.getBean(Greeter.class))); // true
            System.out.println("my beans: " + Arrays.stream(context.getBeanDefinitionNames())
                    .filter(name -> !name.startsWith("org.springframework"))
                    .toList());                                                          // [q1.AppConfig, greeter]
        }
    }
}
