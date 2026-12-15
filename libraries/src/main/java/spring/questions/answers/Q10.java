package spring.questions.answers;

import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Q10: Putting it together: Spring Boot.
 *
 * Spring Boot is Spring plus sensible defaults:
 * - SpringApplication.run creates and refreshes the context, loads application.properties (here
 *   spring/shop.properties), sets up logging, registers a shutdown hook, and calls every
 *   CommandLineRunner once startup is complete.
 * - @SpringBootApplication = @SpringBootConfiguration (it's a @Configuration)
 *                          + @EnableAutoConfiguration
 *                          + @ComponentScan (of this class's package and below).
 *   This answer uses the first two plus @Import instead of a scan, because all the answers share one
 *   package (see Q3).
 * - AUTO-CONFIGURATION: Boot ships hundreds of @Configuration classes, each guarded by conditions such as
 *   @ConditionalOnClass and @ConditionalOnMissingBean. Put a JDBC driver on the classpath and a
 *   DataSource appears. Define your own bean and Boot's default backs off.
 * - @ConfigurationProperties("shop") binds every shop.* property into one typed object. Records give
 *   IMMUTABLE settings. Relaxed binding maps shop.max-items to maxItems, and comma-separated values to a List.
 *
 * Remember:
 * - Boot doesn't replace Spring. It configures Spring for you, and everything in Q1-Q9 still applies.
 * - Auto-configuration = conditional @Configuration classes. Your own beans win.
 * - Typed @ConfigurationProperties records beat scattered @Value annotations for groups of settings.
 * - Normally the main class sits at the ROOT package, with @SpringBootApplication, so the scan finds
 *   everything below it.
 */
public final class Q10 {

    @ConfigurationProperties("shop")
    record ShopProperties(String name, int maxItems, List<String> currencies) {
    }

    record Basket(ShopProperties shop) {
        String add(int items) {
            return items <= shop.maxItems() ? "added " + items + " items" : "rejected: max " + shop.maxItems() + " items";
        }
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EnableConfigurationProperties(ShopProperties.class)
    @Import(Q9.OrderService.class)                          // reuse a bean from Q9
    static class ShopApplication {
        @Bean
        Basket basket(ShopProperties shop) {
            return new Basket(shop);
        }

        @Bean
        CommandLineRunner onStartup(ShopProperties shop, Basket basket, Q9.OrderService orders) {
            return args -> {
                System.out.println("started " + shop.name() + " accepting " + shop.currencies());
                System.out.println(basket.add(2));             // added 2 items
                System.out.println(basket.add(5));             // rejected: max 3 items
                orders.placeOrder("ORD-42", "mouse", 1);       // no listeners registered here: nothing reacts
            };
        }
    }

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ShopApplication.class);
        app.setDefaultProperties(Map.of("spring.config.location", "classpath:/spring/shop.properties"));
        try (ConfigurableApplicationContext context = app.run(args)) {
            System.out.println("beans: " + context.getBeanDefinitionCount() + " (many come from auto-configuration)");
        }
    }
}
