package mockito.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import support.JvmFlags;
import support.TestRunner;

/**
 * Q7: Putting it together: testing an order service.
 *
 * Each test stubs the answers it needs (in stock / out of stock, payment approved / declined), runs
 * placeOrder, then checks the RESULT and the important SIDE EFFECTS, including the ones that must NOT
 * happen (never()).
 *
 * What NOT to mock:
 * - VALUE OBJECTS and records (Order, Money): just create real ones.
 * - The class under test itself.
 * - Types you don't own with complex behaviour (e.g. a JDBC Connection, or an HTTP client). Wrap them in
 *   your own small interface (PaymentGateway), and mock THAT. Test the wrapper with an integration test.
 * - Everything. If a test needs five mocks and twenty stubs, the class has too many responsibilities.
 *
 * Remember:
 * - Test every outcome: success, each failure, and the clean-up after a failure (release stock, save nothing).
 * - Mocks for collaborators with side effects or slow I/O. Real objects for data.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService")
public final class Q7 {

    record Order(String id, String sku, int quantity, long totalPence) {
    }

    interface InventoryClient {
        boolean reserve(String sku, int quantity);

        void release(String sku, int quantity);
    }

    interface PaymentGateway {
        boolean charge(String customer, long pence);
    }

    interface OrderRepository {
        void save(Order order);
    }

    static final class OutOfStockException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        OutOfStockException(String sku) {
            super("out of stock: " + sku);
        }
    }

    static final class PaymentDeclinedException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        PaymentDeclinedException(String customer) {
            super("payment declined for " + customer);
        }
    }

    static final class OrderService {
        private final InventoryClient inventory;
        private final PaymentGateway payments;
        private final OrderRepository orders;

        OrderService(InventoryClient inventory, PaymentGateway payments, OrderRepository orders) {
            this.inventory = inventory;
            this.payments = payments;
            this.orders = orders;
        }

        Order placeOrder(String id, String customer, String sku, int quantity, long unitPence) {
            if (!inventory.reserve(sku, quantity)) {
                throw new OutOfStockException(sku);
            }
            long total = unitPence * quantity;
            if (!payments.charge(customer, total)) {
                inventory.release(sku, quantity);          // undo the reservation
                throw new PaymentDeclinedException(customer);
            }
            Order order = new Order(id, sku, quantity, total);
            orders.save(order);
            return order;
        }
    }

    @Mock
    InventoryClient inventory;

    @Mock
    PaymentGateway payments;

    @Mock
    OrderRepository orders;

    @InjectMocks
    OrderService service;

    @Test
    @DisplayName("happy path: reserves, charges, then saves")
    void happyPath() {
        when(inventory.reserve("BOOK", 2)).thenReturn(true);
        when(payments.charge("alice", 2_000)).thenReturn(true);

        Order order = service.placeOrder("O-1", "alice", "BOOK", 2, 1_000);

        assertEquals(new Order("O-1", "BOOK", 2, 2_000), order);   // a real record, no mocking needed
        InOrder sequence = inOrder(inventory, payments, orders);
        sequence.verify(inventory).reserve("BOOK", 2);
        sequence.verify(payments).charge("alice", 2_000);
        ArgumentCaptor<Order> saved = ArgumentCaptor.forClass(Order.class);
        sequence.verify(orders).save(saved.capture());
        assertEquals(2_000, saved.getValue().totalPence());
    }

    @Test
    @DisplayName("out of stock: no payment is taken and nothing is saved")
    void outOfStock() {
        when(inventory.reserve("BOOK", 2)).thenReturn(false);

        assertThrows(OutOfStockException.class, () -> service.placeOrder("O-2", "alice", "BOOK", 2, 1_000));

        verify(payments, never()).charge(anyString(), anyLong());
        verify(orders, never()).save(any());
    }

    @Test
    @DisplayName("payment declined: stock is released and nothing is saved")
    void paymentDeclined() {
        when(inventory.reserve("BOOK", 1)).thenReturn(true);
        when(payments.charge("bob", 1_000)).thenReturn(false);

        PaymentDeclinedException e = assertThrows(PaymentDeclinedException.class,
                () -> service.placeOrder("O-3", "bob", "BOOK", 1, 1_000));

        assertEquals("payment declined for bob", e.getMessage());
        verify(inventory).release("BOOK", 1);
        verify(orders, never()).save(any());
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.mockitoAgent(), Q7.class, args)) {
            return;
        }
        TestRunner.run(Q7.class);
    }
}
