package features.oop.examples;

import java.util.List;

/**
 * Polymorphism: code written against a supertype works with every subtype. Which method runs depends on
 * the actual object at runtime.
 */
public final class PolymorphismExample {

    interface Notifier {
        void send(String message);
    }

    static final class EmailNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println("Email: " + message);
        }
    }

    static final class SmsNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println("SMS: " + message);
        }
    }

    // Knows nothing about email or SMS, only Notifier
    static void broadcast(List<Notifier> notifiers, String message) {
        for (Notifier notifier : notifiers) {
            notifier.send(message); // each object's own send() runs
        }
    }

    public static void main(String[] args) {
        broadcast(List.of(new EmailNotifier(), new SmsNotifier()), "Build passed");
    }
}
