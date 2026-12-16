package features.keywords.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * final means "can't be changed after this point", but WHAT can't change depends on where it is:
 *
 *   final field       assigned exactly once, in its declaration or the constructor. Make this your
 *                     DEFAULT: it documents intent, the compiler checks every constructor sets it, and
 *                     the Java memory model guarantees other threads see it correctly once the
 *                     constructor has finished (threading, and low-latency memorymodel).
 *   final local/param can't be reassigned. Optional: many teams don't bother, since lambdas only need
 *                     "effectively final" (lambdas Q6). Useful to mark something that must not change.
 *   final method      can't be overridden. Use it when subclasses must not change a step (e.g. a
 *                     template method that enforces validation).
 *   final class       can't be extended. Use it for immutable value classes (String, Integer, records
 *                     are implicitly final) and for classes not designed for inheritance.
 *
 * final is about the VARIABLE, not the OBJECT: a final List can't point at a different list, but you
 * can still add to it. For real immutability, also copy and wrap (Q5, and OOP's ImmutableClassExample).
 *
 * Bonus: static final fields with constant values (static final int MAX = 10) are compile-time
 * constants, copied into the code that uses them.
 */
public final class FinalExample {                              // final class: no subclasses

    static class Payment {
        private final long amount;                             // must be set once, in the constructor
        private final List<String> log = new ArrayList<>();    // the reference is final, the list is not

        Payment(long amount) {
            this.amount = amount;
        }

        /** final method: subclasses can't skip the validation. */
        final void process() {
            if (amount <= 0) {
                throw new IllegalStateException("amount must be positive");
            }
            log.add("validated");
            send();
        }

        /** Subclasses may change this step. */
        void send() {
            log.add("sent " + amount);
        }

        long amount() {
            return amount;
        }

        List<String> log() {
            return log;
        }
    }

    static final class CardPayment extends Payment {
        CardPayment(long amount) {
            super(amount);
        }

        @Override
        void send() {
            log().add("charged card " + amount());
        }
        // void process() { }   <- compile error: process() is final in Payment
    }

    public static void main(String[] args) {
        final int retries = 3;                                 // final local
        // retries = 4;                                        <- compile error
        Payment payment = new CardPayment(50);
        payment.process();
        payment.log().add("changed from outside!");            // final field, but the list is mutable
        System.out.println(payment.log() + " after " + retries + " retries allowed");
        // [validated, charged card 50, changed from outside!] after 3 retries allowed
    }
}
