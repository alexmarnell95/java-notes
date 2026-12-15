package spring.examples;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * Stereotype annotations + constructor injection. In a real app @ComponentScan (or @SpringBootApplication)
 * finds these classes; here they're registered directly.
 */
public final class ComponentExample {

    @Component
    static class Clock {
        String now() {
            return "12:00";
        }
    }

    @Service
    static class GreetingService {
        private final Clock clock;

        GreetingService(Clock clock) {             // one constructor: no @Autowired needed
            this.clock = clock;
        }

        String greet(String name) {
            return "Hello " + name + ", it's " + clock.now();
        }
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(Clock.class, GreetingService.class)) {
            System.out.println(context.getBean(GreetingService.class).greet("Alex")); // Hello Alex, it's 12:00
        }
    }
}
