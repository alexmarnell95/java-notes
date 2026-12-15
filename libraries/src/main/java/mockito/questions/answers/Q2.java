package mockito.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import support.JvmFlags;
import support.TestRunner;

/**
 * Q2: Stubbing return values and exceptions.
 *
 *   thenReturn(a, b, c)    consecutive calls return a, then b, then c (and c from then on)
 *   thenThrow(exception)   simulate a failure: timeouts, errors from the dependency
 *   thenAnswer(inv -> ...) compute the result from the actual arguments
 *   doThrow(e).when(mock).voidMethod(...)   void methods can't go inside when(...), so use the do... form
 *
 * Unstubbed methods return "empty" values: null for objects, 0 / false for primitives, EMPTY
 * collections, Optional.empty() and empty streams. So a forgotten stub often shows up as a puzzling
 * null or 0 rather than an error.
 *
 * Remember:
 * - Stubbing FAILURES (thenThrow) is one of the best uses of mocks: error paths are hard to trigger for real.
 * - void method -> doThrow(...).when(mock).method(). The same form exists as doReturn and doAnswer.
 * - When several stubs match a call, the LAST one defined wins. Put general stubs first, specific ones after.
 */
public final class Q2 {

    interface ExchangeRates {
        double rate(String from, String to);

        List<String> currencies();

        Optional<String> lastError();

        void refresh();
    }

    @Test
    void consecutiveValues() {
        ExchangeRates rates = mock(ExchangeRates.class);
        when(rates.rate("GBP", "USD")).thenReturn(1.25, 1.27, 1.30);
        assertEquals(1.25, rates.rate("GBP", "USD"));
        assertEquals(1.27, rates.rate("GBP", "USD"));
        assertEquals(1.30, rates.rate("GBP", "USD"));
        assertEquals(1.30, rates.rate("GBP", "USD"));           // the last value repeats
    }

    @Test
    void throwingAndAnswering() {
        ExchangeRates rates = mock(ExchangeRates.class);
        when(rates.rate("GBP", "XXX")).thenThrow(new IllegalArgumentException("unknown currency XXX"));
        when(rates.rate(anyString(), anyString())).thenAnswer(invocation ->
                invocation.getArgument(0).equals(invocation.getArgument(1)) ? 1.0 : 2.0);

        assertEquals(1.0, rates.rate("EUR", "EUR"));
        assertEquals(2.0, rates.rate("EUR", "JPY"));
        // the later, more general stub wins for GBP/XXX too, so check that ordering in your tests
        assertEquals(2.0, rates.rate("GBP", "XXX"));
    }

    @Test
    void specificStubAfterGeneralOne() {
        ExchangeRates rates = mock(ExchangeRates.class);
        when(rates.rate(anyString(), anyString())).thenReturn(2.0);
        when(rates.rate("GBP", "XXX")).thenThrow(new IllegalArgumentException("unknown currency XXX"));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> rates.rate("GBP", "XXX"));
        assertEquals("unknown currency XXX", e.getMessage());
    }

    @Test
    void defaultsForUnstubbedMethods() {
        ExchangeRates rates = mock(ExchangeRates.class);
        assertEquals(0.0, rates.rate("A", "B"));
        assertTrue(rates.currencies().isEmpty());
        assertTrue(rates.lastError().isEmpty());
    }

    @Test
    void voidMethodThrows() {
        ExchangeRates rates = mock(ExchangeRates.class);
        doThrow(new IllegalStateException("feed down")).when(rates).refresh();
        assertThrows(IllegalStateException.class, rates::refresh);
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.mockitoAgent(), Q2.class, args)) {
            return;
        }
        TestRunner.run(Q2.class);
    }
}
