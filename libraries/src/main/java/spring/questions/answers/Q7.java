package spring.questions.answers;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Q7: Profiles.
 *
 * @Profile("dev") on a bean (or a whole @Configuration) means: only create it when the "dev" profile is
 * ACTIVE. Profiles are switched on with spring.profiles.active=dev (a system property, an environment
 * variable, or in Spring Boot a property), or in code with environment.setActiveProfiles(...).
 * "!prod" means "any profile except prod". With no active profile, the "default" profile is active.
 *
 * Use profiles when whole beans change between environments: a fake versus a real price feed, an
 * in-memory versus a real database. When only VALUES change (a URL, a timeout), use properties
 * (Q6, and Spring Boot's application-dev.properties).
 *
 * Remember:
 * - @Profile chooses WHICH beans exist. Properties choose their SETTINGS.
 * - Set profiles before the context refreshes: new context(), setActiveProfiles, register, refresh.
 * - Keep profile differences small, or "works in dev, fails in prod" becomes likely.
 */
public final class Q7 {

    interface PriceFeed {
        String latest(String symbol);
    }

    @Configuration
    static class FeedConfig {
        @Bean
        @Profile("dev")
        PriceFeed fakePriceFeed() {
            return symbol -> symbol + " 100.00 (fake)";
        }

        @Bean
        @Profile("prod")
        PriceFeed livePriceFeed() {
            return symbol -> symbol + " 187.42 (live exchange feed)";
        }

        @Bean
        @Profile("default")
        PriceFeed noFeedConfigured() {
            return symbol -> symbol + " n/a (no profile active)";
        }
    }

    static void run(String... profiles) {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles(profiles);    // must happen before refresh()
            context.register(FeedConfig.class);
            context.refresh();
            System.out.printf("%-10s -> %s%n", String.join(",", profiles), context.getBean(PriceFeed.class).latest("AAPL"));
        }
    }

    public static void main(String[] args) {
        run("dev");     // AAPL 100.00 (fake)
        run("prod");    // AAPL 187.42 (live exchange feed)
        run();          // AAPL n/a (no profile active)
    }
}
