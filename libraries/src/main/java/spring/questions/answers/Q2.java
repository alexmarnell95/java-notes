package spring.questions.answers;

import org.springframework.beans.factory.NoUniqueBeanDefinitionException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Q2: @Configuration and @Bean.
 *
 * A @Bean method's PARAMETERS are its dependencies: Spring finds a bean of each parameter type and
 * passes it in. The BEAN NAME is the method name ("cardGateway"), unless you give one with
 * @Bean("name"). Scanned components (Q3) are named after their class: OrderService -> "orderService".
 *
 * Two beans of the same type, and you ask for "the" PaymentGateway: NoUniqueBeanDefinitionException.
 * Spring can't guess. The fixes:
 * - @Primary: "use this one unless told otherwise".
 * - @Qualifier("beanName") on the injection point: "I want that specific one".
 *
 * Remember:
 * - Use @Bean for classes you can't annotate (library classes), or when creating them needs logic.
 * - Ambiguity = NoUniqueBeanDefinitionException. Fix it with @Primary or @Qualifier, or inject
 *   List<PaymentGateway> to get them all.
 * - @Configuration classes are proxied, so calling one @Bean method from another still returns the
 *   singleton. Prefer method parameters anyway, because they're clearer.
 */
public final class Q2 {

    interface PaymentGateway {
        String charge(long pence);
    }

    record PaymentService(PaymentGateway gateway) {
        String pay(long pence) {
            return gateway.charge(pence);
        }
    }

    @Configuration
    static class OneGateway {
        @Bean
        PaymentGateway cardGateway() {
            return pence -> "card charged " + pence;
        }

        @Bean
        PaymentService paymentService(PaymentGateway gateway) {   // injected by type
            return new PaymentService(gateway);
        }
    }

    @Configuration
    static class TwoGateways {
        @Bean
        PaymentGateway cardGateway() {
            return pence -> "card charged " + pence;
        }

        @Bean
        PaymentGateway paypalGateway() {
            return pence -> "PayPal charged " + pence;
        }
    }

    @Configuration
    static class TwoGatewaysFixed {
        @Bean
        @Primary
        PaymentGateway cardGateway() {
            return pence -> "card charged " + pence;
        }

        @Bean
        PaymentGateway paypalGateway() {
            return pence -> "PayPal charged " + pence;
        }

        @Bean
        PaymentService defaultService(PaymentGateway gateway) {                       // gets the @Primary one
            return new PaymentService(gateway);
        }

        @Bean
        PaymentService paypalService(@Qualifier("paypalGateway") PaymentGateway gateway) { // asks by name
            return new PaymentService(gateway);
        }
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(OneGateway.class)) {
            System.out.println(context.getBean(PaymentService.class).pay(500));        // card charged 500
        }

        try (var context = new AnnotationConfigApplicationContext(TwoGateways.class)) {
            context.getBean(PaymentGateway.class);
        } catch (NoUniqueBeanDefinitionException e) {
            System.out.println("NoUniqueBeanDefinitionException: found " + e.getBeanNamesFound());
        }

        try (var context = new AnnotationConfigApplicationContext(TwoGatewaysFixed.class)) {
            System.out.println(context.getBean("defaultService", PaymentService.class).pay(100)); // card charged 100
            System.out.println(context.getBean("paypalService", PaymentService.class).pay(100));  // PayPal charged 100
        }
    }
}
