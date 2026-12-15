package mockito.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import support.JvmFlags;
import support.TestRunner;

/**
 * Q5: @Mock, @InjectMocks and strict stubs.
 *
 * @ExtendWith(MockitoExtension.class) lets Mockito manage the test's fields:
 *   @Mock         creates a fresh mock for every test
 *   @InjectMocks  creates the class under test, passing the mocks to its constructor (matched by type)
 *   @Captor       creates an ArgumentCaptor
 *
 * STRICT STUBS (the extension's default): a test FAILS with UnnecessaryStubbingException if it stubs
 * something the code never calls. An unused stub usually means the test is wrong, or out of date with
 * the code, so this catches it. If a stub really is optional, mark it lenient().when(...).
 * StrictStubsDemo below is meant to fail, to show the error.
 *
 * Remember:
 * - Extension + @Mock + @InjectMocks removes the mock(...) boilerplate. Still prefer constructor
 *   injection in your classes, so @InjectMocks has a clear constructor to call.
 * - Strict stubs keep tests honest: every stub must be used.
 */
@ExtendWith(MockitoExtension.class)
public final class Q5 {

    interface PriceSource {
        long priceInPence(String sku);
    }

    interface TaxRules {
        int vatPercent(String sku);
    }

    static final class Checkout {
        private final PriceSource prices;
        private final TaxRules tax;

        Checkout(PriceSource prices, TaxRules tax) {
            this.prices = prices;
            this.tax = tax;
        }

        long totalWithVat(String sku, int quantity) {
            long net = prices.priceInPence(sku) * quantity;
            return net + net * tax.vatPercent(sku) / 100;
        }
    }

    @Mock
    PriceSource prices;

    @Mock
    TaxRules tax;

    @InjectMocks
    Checkout checkout;               // new Checkout(prices, tax)

    @Test
    void addsVat() {
        when(prices.priceInPence("BOOK")).thenReturn(1_000L);
        when(tax.vatPercent("BOOK")).thenReturn(20);

        assertEquals(6_000, checkout.totalWithVat("BOOK", 5));
        verify(prices).priceInPence("BOOK");
    }

    /** Stubs a method the code never calls: strict stubs report it. */
    @ExtendWith(MockitoExtension.class)
    static final class StrictStubsDemo {
        @Mock
        PriceSource prices;

        @Mock
        TaxRules tax;

        @Test
        void unusedStubFails() {
            when(prices.priceInPence("BOOK")).thenReturn(1_000L);
            when(prices.priceInPence("PEN")).thenReturn(150L);          // never used
            when(tax.vatPercent("BOOK")).thenReturn(20);
            assertEquals(1_200, new Checkout(prices, tax).totalWithVat("BOOK", 1));
        }
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.mockitoAgent(), Q5.class, args)) {
            return;
        }
        TestRunner.run(Q5.class);
        System.out.println("StrictStubsDemo (expected to FAIL with UnnecessaryStubbingException):");
        TestRunner.run(StrictStubsDemo.class);
    }
}
