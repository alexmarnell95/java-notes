package spring.examples;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * @PostConstruct / @PreDestroy, and singleton vs prototype scope.
 */
public final class LifecycleAndScopeExample {

    @Component                                        // singleton by default
    static class Cache {
        @PostConstruct
        void warmUp() {
            System.out.println("cache warmed up");
        }

        @PreDestroy
        void flush() {
            System.out.println("cache flushed");      // runs when the context closes
        }
    }

    @Component
    @Scope("prototype")                               // a new instance for every getBean
    static class Request {
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(Cache.class, Request.class)) {
            System.out.println("same Cache:   " + (context.getBean(Cache.class) == context.getBean(Cache.class)));     // true
            System.out.println("same Request: " + (context.getBean(Request.class) == context.getBean(Request.class))); // false
        }
    }
}
