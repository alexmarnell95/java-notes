package spring.examples;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;

/**
 * @PropertySource + @Value for settings, @Profile to choose between beans.
 */
public final class PropertiesAndProfilesExample {

    interface Storage {
        String describe();
    }

    @Configuration
    @PropertySource("classpath:spring/app.properties")
    static class AppConfig {
        @Bean
        @Profile("dev")
        Storage inMemory(@Value("${app.name}") String appName) {
            return () -> appName + " using in-memory storage";
        }

        @Bean
        @Profile("prod")
        Storage database(@Value("${app.db-url:jdbc:postgresql://db/prod}") String url) { // default value
            return () -> "using database " + url;
        }
    }

    public static void main(String[] args) {
        for (String profile : new String[] {"dev", "prod"}) {
            try (var context = new AnnotationConfigApplicationContext()) {
                context.getEnvironment().setActiveProfiles(profile);
                context.register(AppConfig.class);
                context.refresh();
                System.out.println(profile + ": " + context.getBean(Storage.class).describe());
            }
        }
    }
}
