package features.equalshashcode.examples;

import java.util.Objects;

/**
 * equals() and inheritance don't mix well. If a subclass adds a field to equals(), symmetry breaks:
 * parent.equals(child) is true, but child.equals(parent) is false. Collections then behave unpredictably.
 *
 * Fixes: make classes with equals() final, and use composition (HAS-A) instead of extending them.
 * (Comparing getClass() instead of using instanceof restores symmetry, but then a subclass object never
 * equals a parent object, even when it adds no fields.)
 */
public final class EqualsInheritanceExample {

    static class Ticket {
        private final int number;

        Ticket(int number) {
            this.number = number;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Ticket other && number == other.number; // a SeatedTicket is a Ticket too
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(number);
        }
    }

    static final class SeatedTicket extends Ticket {
        private final String seat;

        SeatedTicket(int number, String seat) {
            super(number);
            this.seat = seat;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof SeatedTicket other && super.equals(o) && seat.equals(other.seat);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), seat);
        }
    }

    /** The fix: contain a ticket instead of being one. Never equal to a plain ticket, in either direction. */
    record Booking(TicketNumber ticket, String seat) {
    }

    record TicketNumber(int number) {
    }

    public static void main(String[] args) {
        Ticket plain = new Ticket(7);
        SeatedTicket seated = new SeatedTicket(7, "A1");
        System.out.println(plain.equals(seated));          // true
        System.out.println(seated.equals(plain));          // false: not symmetric!

        TicketNumber number = new TicketNumber(7);
        Booking booking = new Booking(number, "A1");
        System.out.println(number.equals(booking) + " " + booking.equals(number)); // false false
        System.out.println(booking.equals(new Booking(new TicketNumber(7), "A1"))); // true
    }
}
