package spring.questions.answers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Q6: External configuration: @Value, @PropertySource and Environment.
 *
 * @PropertySource adds a properties file to the ENVIRONMENT, Spring's single view of all configuration.
 * @Value("${key}") injects a value, converted to the parameter's type (int, Duration, boolean...).
 *   ${key:default}         a default if the key is missing (otherwise startup fails)
 *   ${a} inside a value    placeholders can refer to other properties (app.greeting uses ${app.name})
 *   #{...}                 a SpEL EXPRESSION, e.g. #{${app.max-orders} * 2}
 * Environment.getProperty(key, type, default) reads the same values in code.
 *
 * Precedence (highest first, in plain Spring): JVM system properties (-Dkey=value), then OS
 * environment variables, then @PropertySource files. So -Dapp.max-orders=500 overrides the file
 * without touching it. Spring Boot adds more sources: command-line arguments, application.properties,
 * and profile-specific files.
 *
 * Remember:
 * - Configuration lives OUTSIDE the code. Spring merges every source into one Environment, by precedence.
 * - ${key:default} for optional settings. A missing key with no default stops startup, which is good.
 * - Several related settings? Spring Boot's @ConfigurationProperties binds them into one typed object
 *   (Q10). That's tidier than many @Value annotations.
 */
public final class Q6 {

    @Configuration
    @PropertySource("classpath:spring/app.properties")
    static class AppConfig {
    }

    @Component
    static class OrderSettings {
        final String name;
        final int maxOrders;
        final String region;
        final String greeting;
        final int doubled;

        OrderSettings(@Value("${app.name}") String name,
                      @Value("${app.max-orders}") int maxOrders,               // converted to int
                      @Value("${app.region:eu-west}") String region,           // missing: use the default
                      @Value("${app.greeting}") String greeting,               // placeholder inside the value
                      @Value("#{${app.max-orders} * 2}") int doubled) {        // a SpEL expression
            this.name = name;
            this.maxOrders = maxOrders;
            this.region = region;
            this.greeting = greeting;
            this.doubled = doubled;
        }
    }

    static void show(String label) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class, OrderSettings.class)) {
            OrderSettings s = context.getBean(OrderSettings.class);
            Environment env = context.getEnvironment();
            System.out.println(label);
            System.out.println("  name=" + s.name + ", maxOrders=" + s.maxOrders + ", region=" + s.region + ", doubled=" + s.doubled);
            System.out.println("  greeting=" + s.greeting);
            System.out.println("  Environment: app.max-orders=" + env.getProperty("app.max-orders", Integer.class)
                    + ", app.timeout=" + env.getProperty("app.timeout", "30s"));
        }
    }

    public static void main(String[] args) {
        show("from the file:");                       // maxOrders=100, region=eu-west, greeting=Welcome to Order Service
        System.setProperty("app.max-orders", "500");   // like running with -Dapp.max-orders=500
        show("with -Dapp.max-orders=500:");           // maxOrders=500, doubled=1000
        System.clearProperty("app.max-orders");
    }
}
