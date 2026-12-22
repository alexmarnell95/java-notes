package features.exceptions.examples;

/**
 * A custom exception: extend Exception (checked) or RuntimeException (unchecked), add useful fields, and
 * keep a constructor that takes a cause.
 *
 * Make it CHECKED when the caller can reasonably recover and shouldn't be able to forget (sold out: offer
 * another date). Make it UNCHECKED for bugs, bad arguments, and failures nobody nearby can fix. Most modern
 * code prefers unchecked.
 */
public final class CustomExceptionExample {

    /** Unchecked. */
    static final class OrderNotFoundException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        private final String orderId;

        OrderNotFoundException(String orderId) {
            this(orderId, null);
        }

        OrderNotFoundException(String orderId, Throwable cause) {
            super("order not found: " + orderId, cause);
            this.orderId = orderId;
        }

        String orderId() {
            return orderId;
        }
    }

    /** Checked: callers of book() must handle it. The numbers are kept as fields, not just in the message. */
    static final class SoldOutException extends Exception {
        private static final long serialVersionUID = 1L;
        private final int seatsLeft;

        SoldOutException(int wanted, int seatsLeft) {
            super("wanted " + wanted + " seats, only " + seatsLeft + " left");
            this.seatsLeft = seatsLeft;
        }

        int seatsLeft() {
            return seatsLeft;
        }
    }

    static String findOrder(String id) {
        if (!id.startsWith("ORD")) {
            throw new OrderNotFoundException(id);
        }
        return "Order " + id;
    }

    static void book(int seats) throws SoldOutException {
        if (seats > 3) {
            throw new SoldOutException(seats, 3);
        }
        System.out.println("booked " + seats);
    }

    public static void main(String[] args) {
        System.out.println(findOrder("ORD-1"));                 // Order ORD-1
        try {
            findOrder("X-9");
        } catch (OrderNotFoundException e) {
            System.out.println(e.getMessage() + " (id field: " + e.orderId() + ")"); // order not found: X-9 (id field: X-9)
        }
        try {
            book(2);                                            // booked 2
            book(5);
        } catch (SoldOutException e) {
            System.out.println(e.getMessage());                 // wanted 5 seats, only 3 left
            System.out.println("try " + e.seatsLeft() + " seats instead"); // try 3 seats instead
        }
    }
}
