package features.oop.examples;

import java.util.List;

/**
 * Polymorphism: code written against a supertype works with every subtype, including ones added later.
 * Which method runs depends on the actual object at runtime. It replaces chains of "if it's an email...".
 */
public final class PolymorphismExample {

    interface Notifier {
        void send(String message);

        int costInPence();
    }

    static final class EmailNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println("Email: " + message);
        }

        @Override
        public int costInPence() {
            return 0;
        }
    }

    static final class SmsNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println("SMS: " + message);
        }

        @Override
        public int costInPence() {
            return 4;
        }
    }

    /** Added last: broadcast() and cheapest() didn't need to change. */
    static final class LetterNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println("Letter: " + message);
        }

        @Override
        public int costInPence() {
            return 85;
        }
    }

    /** Knows nothing about email, SMS or letters, only Notifier. Returns the total cost. */
    static int broadcast(List<Notifier> notifiers, String message) {
        int total = 0;
        for (Notifier notifier : notifiers) {
            notifier.send(message);                 // each object's own send() runs
            total += notifier.costInPence();
        }
        return total;
    }

    static Notifier cheapest(List<Notifier> notifiers) {
        Notifier best = notifiers.get(0);
        for (Notifier notifier : notifiers) {
            if (notifier.costInPence() < best.costInPence()) {
                best = notifier;
            }
        }
        return best;
    }

    public static void main(String[] args) {
        List<Notifier> all = List.of(new SmsNotifier(), new EmailNotifier(), new LetterNotifier());
        System.out.println(broadcast(all, "Build passed") + "p"); // SMS, Email, Letter, then 89p
        cheapest(all).send("Cheap one");            // Email: Cheap one
    }
}
