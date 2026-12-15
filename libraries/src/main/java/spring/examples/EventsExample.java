package spring.examples;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Publish an event; any bean with a matching @EventListener method reacts (synchronously, same thread).
 */
public final class EventsExample {

    record UserRegistered(String email) {
    }

    @Component
    static class Registration {
        private final ApplicationEventPublisher events;

        Registration(ApplicationEventPublisher events) {
            this.events = events;
        }

        void register(String email) {
            System.out.println("registered " + email);
            events.publishEvent(new UserRegistered(email));
        }
    }

    @Component
    static class WelcomeEmail {
        @EventListener
        void on(UserRegistered event) {
            System.out.println("sending welcome email to " + event.email());
        }
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(Registration.class, WelcomeEmail.class)) {
            context.getBean(Registration.class).register("alex@example.com");
        }
    }
}
