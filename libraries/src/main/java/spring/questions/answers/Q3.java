package spring.questions.answers;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.UnsatisfiedDependencyException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

/**
 * Q3: Component scanning and constructor injection.
 *
 * @Component marks a class for Spring to create. @Service, @Repository and @Controller are the same
 * thing with a more descriptive name. (@Repository also translates database exceptions.)
 * @ComponentScan searches a package (and its subpackages) for them, so you don't list every bean.
 *
 * Constructor injection: a class with ONE constructor needs no @Autowired. Spring calls it and passes a
 * bean for each parameter. A missing dependency fails AT STARTUP with UnsatisfiedDependencyException,
 * not later with a NullPointerException.
 *
 *   constructor  fields can be final, dependencies are visible and required, easy to test with `new`. PREFER.
 *   setter       for optional dependencies that can change.
 *   field        @Autowired on a private field: short, but hides dependencies, can't be final, and
 *                needs Spring (or reflection) to test. Avoid.
 *
 * About the filter: every answer in this folder shares one package, so a plain scan would also pick up
 * other questions' components. The regex excludes any class that isn't nested in Q3. In a real app, each
 * application has its own package, and a plain @ComponentScan (or @SpringBootApplication) is enough.
 *
 * Remember:
 * - Stereotypes + scanning for YOUR classes. @Bean methods for third-party classes.
 * - Constructor injection, with final fields. No @Autowired needed for a single constructor.
 * - Missing beans fail fast at startup. That's a feature. (Spring also logs the failure as a WARNING.)
 */
public final class Q3 {

    @Repository
    static class OrderRepository {
        private final List<String> orders = new ArrayList<>();

        void save(String order) {
            orders.add(order);
        }

        int count() {
            return orders.size();
        }
    }

    @Component
    static class EmailNotifier {
        void send(String message) {
            System.out.println("  email: " + message);
        }
    }

    @Service
    static class OrderService {
        private final OrderRepository repository;
        private final EmailNotifier notifier;

        OrderService(OrderRepository repository, EmailNotifier notifier) {   // constructor injection
            this.repository = repository;
            this.notifier = notifier;
        }

        void placeOrder(String item) {
            repository.save(item);
            notifier.send("order placed for " + item);
        }

        int orderCount() {
            return repository.count();
        }
    }

    @Configuration
    @ComponentScan(basePackageClasses = Q3.class,
            excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "^(?!.*\\.Q3\\$).*"))
    static class AppConfig {
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            OrderService service = context.getBean(OrderService.class);
            service.placeOrder("book");
            service.placeOrder("pen");
            System.out.println("orders: " + service.orderCount());                    // 2
            System.out.println("bean name: " + context.getBeanNamesForType(OrderService.class)[0]); // q3.OrderService
        }

        try (var context = new AnnotationConfigApplicationContext(OrderService.class)) { // no repository or notifier
            System.out.println("started?! " + context.getBeanDefinitionCount());       // never reached
        } catch (UnsatisfiedDependencyException e) {
            System.out.println("startup failed: UnsatisfiedDependencyException (no OrderRepository bean)");
        }
    }
}
