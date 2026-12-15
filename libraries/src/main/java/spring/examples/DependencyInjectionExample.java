package spring.examples;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wiring beans with @Configuration + @Bean: a @Bean method's parameters are its dependencies.
 */
public final class DependencyInjectionExample {

    record Database(String url) {
    }

    record UserRepository(Database database) {
        String findUser(int id) {
            return "user " + id + " from " + database.url();
        }
    }

    @Configuration
    static class AppConfig {
        @Bean
        Database database() {
            return new Database("jdbc:h2:mem:test");
        }

        @Bean
        UserRepository userRepository(Database database) {     // Spring passes in the Database bean
            return new UserRepository(database);
        }
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            System.out.println(context.getBean(UserRepository.class).findUser(7)); // user 7 from jdbc:h2:mem:test
        }
    }
}
