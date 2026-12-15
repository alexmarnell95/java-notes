package spring.questions.answers;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Q5: Bean lifecycle: @PostConstruct and @PreDestroy.
 *
 * For each singleton:
 *   1. constructor (with constructor injection, the dependencies arrive here)
 *   2. setter and field injection
 *   3. @PostConstruct: the bean is fully wired, so it's safe to start things
 *   4. ... in use ...
 *   5. @PreDestroy, when the context closes: release resources
 *
 * Why @PostConstruct, not the constructor: with setter or field injection, the dependencies aren't set
 * yet inside the constructor. Starting threads or connections in a constructor also makes the class hard
 * to create in tests. Keep constructors cheap.
 *
 * PROTOTYPE beans: Spring creates them and runs @PostConstruct, then forgets them. @PreDestroy is NOT
 * called. The caller owns their clean-up.
 *
 * Remember:
 * - @PostConstruct / @PreDestroy come from jakarta.annotation (not Spring). For @Bean methods,
 *   @Bean(initMethod = "...", destroyMethod = "...") does the same.
 *   (A @Bean's public close() or shutdown() method is also called automatically.)
 * - @PreDestroy only runs if the context is CLOSED: use try-with-resources, or
 *   context.registerShutdownHook(). Spring Boot does this for you.
 */
public final class Q5 {

    @Component
    static class Settings {
        Settings() {
            System.out.println("1. Settings constructor");
        }

        int poolSize() {
            return 3;
        }
    }

    @Component
    static class ConnectionPool {
        private final Settings settings;
        private int open;

        ConnectionPool(Settings settings) {
            this.settings = settings;
            System.out.println("2. ConnectionPool constructor (dependencies injected)");
        }

        @PostConstruct
        void start() {
            open = settings.poolSize();
            System.out.println("3. @PostConstruct: opened " + open + " connections");
        }

        void query(String sql) {
            System.out.println("4. using a connection for: " + sql);
        }

        @PreDestroy
        void stop() {
            System.out.println("5. @PreDestroy: closed " + open + " connections");
            open = 0;
        }
    }

    @Component
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    static class TempFile {
        @PostConstruct
        void create() {
            System.out.println("   prototype @PostConstruct runs");
        }

        @PreDestroy
        void delete() {
            System.out.println("   prototype @PreDestroy runs (never printed)");
        }
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(Settings.class, ConnectionPool.class, TempFile.class)) {
            context.getBean(ConnectionPool.class).query("select 1");
            context.getBean(TempFile.class);
            System.out.println("closing the context...");
        }
        System.out.println("context closed");
    }
}
