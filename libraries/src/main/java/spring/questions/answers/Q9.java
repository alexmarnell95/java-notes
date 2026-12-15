package spring.questions.answers;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * Q9: Application events.
 *
 * The publisher calls ApplicationEventPublisher.publishEvent(anyObject). Every bean method annotated
 * @EventListener whose parameter type matches gets called. The publisher doesn't know who's listening,
 * so new reactions can be added without touching OrderService. That's LOOSE COUPLING. (It's also an
 * example of the observer pattern.)
 *
 * By default, listeners run SYNCHRONOUSLY, on the PUBLISHER'S THREAD, one after another, before
 * publishEvent returns. So a slow or failing listener slows down or breaks the publisher. @Order sets
 * the order. @Async (with @EnableAsync) runs a listener on another thread.
 * Spring publishes its own events too, e.g. ContextRefreshedEvent when startup finishes.
 *
 * Remember:
 * - Events are any object (records work well). Listen with @EventListener on a method.
 * - Synchronous and same-thread by default. An exception in a listener propagates to the publisher.
 * - Inside database transactions, @TransactionalEventListener runs only after a successful commit
 *   (e.g. "send the email only if the order was really saved").
 */
public final class Q9 {

    record OrderPlaced(String orderId, String item, int quantity) {
    }

    @Service
    static class OrderService {
        private final ApplicationEventPublisher events;

        OrderService(ApplicationEventPublisher events) {
            this.events = events;
        }

        void placeOrder(String orderId, String item, int quantity) {
            System.out.println("OrderService: saving " + orderId + " on " + Thread.currentThread().getName());
            events.publishEvent(new OrderPlaced(orderId, item, quantity));
            System.out.println("OrderService: publishEvent returned");
        }
    }

    @Component
    static class StockListener {
        @EventListener
        @Order(1)
        void on(OrderPlaced event) {
            System.out.println("  1. stock: reserve " + event.quantity() + " x " + event.item()
                    + " on " + Thread.currentThread().getName());
        }
    }

    @Component
    static class EmailListener {
        @EventListener
        @Order(2)
        void on(OrderPlaced event) {
            System.out.println("  2. email: confirmation for " + event.orderId());
        }

        @EventListener
        void started(ContextRefreshedEvent event) {
            System.out.println("(context started: Spring's own event)");
        }
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(OrderService.class, EmailListener.class, StockListener.class)) {
            context.getBean(OrderService.class).placeOrder("ORD-1", "keyboard", 2);
        }
    }
}
