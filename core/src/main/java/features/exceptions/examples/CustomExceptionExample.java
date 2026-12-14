package features.exceptions.examples;

/**
 * A custom exception: extend Exception (checked) or RuntimeException (unchecked), add useful fields, and
 * keep a constructor that takes a cause.
 */
public final class CustomExceptionExample {

    static final class OrderNotFoundException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        private final String orderId;

        OrderNotFoundException(String orderId) {
            super("order not found: " + orderId);
            this.orderId = orderId;
        }

        OrderNotFoundException(String orderId, Throwable cause) {
            super("order not found: " + orderId, cause);
            this.orderId = orderId;
        }

        String orderId() {
            return orderId;
        }
    }

    static String findOrder(String id) {
        if (!id.startsWith("ORD")) {
            throw new OrderNotFoundException(id);
        }
        return "Order " + id;
    }

    public static void main(String[] args) {
        System.out.println(findOrder("ORD-1"));
        try {
            findOrder("X-9");
        } catch (OrderNotFoundException e) {
            System.out.println(e.getMessage() + " (id field: " + e.orderId() + ")");
        }
    }
}
