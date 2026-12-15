package mockito.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import support.JvmFlags;
import support.TestRunner;

/**
 * @ExtendWith(MockitoExtension.class) + @Mock + @InjectMocks: no manual mock() calls.
 */
@ExtendWith(MockitoExtension.class)
public final class MockitoExtensionExample {

    interface StockService {
        int quantity(String sku);
    }

    static final class Shop {
        private final StockService stock;

        Shop(StockService stock) {
            this.stock = stock;
        }

        boolean canSell(String sku, int wanted) {
            return stock.quantity(sku) >= wanted;
        }
    }

    @Mock
    StockService stock;               // a new mock for every test

    @InjectMocks
    Shop shop;                        // new Shop(stock)

    @Test
    void sellsWhenEnoughStock() {
        when(stock.quantity("PEN")).thenReturn(5);
        assertEquals(true, shop.canSell("PEN", 3));
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.mockitoAgent(), MockitoExtensionExample.class, args)) {
            return;
        }
        TestRunner.run(MockitoExtensionExample.class);
    }
}
