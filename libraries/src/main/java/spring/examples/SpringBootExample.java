package spring.examples;

import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * The smallest Spring Boot app: SpringApplication.run + a CommandLineRunner.
 * In a real app you'd put @SpringBootApplication on a class in your root package instead
 * (= @SpringBootConfiguration + @EnableAutoConfiguration + @ComponentScan).
 */
@SpringBootConfiguration
@EnableAutoConfiguration
public class SpringBootExample {

    @Bean
    CommandLineRunner hello() {
        return args -> System.out.println("Hello from Spring Boot");   // runs once startup is complete
    }

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(SpringBootExample.class);
        app.setDefaultProperties(Map.of("spring.main.banner-mode", "off"));
        app.run(args).close();
    }
}
