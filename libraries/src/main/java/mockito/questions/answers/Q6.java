package mockito.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import support.JvmFlags;
import support.TestRunner;

/**
 * Q6: Spies and partial mocks.
 *
 * spy(realObject) wraps a REAL object. Every call runs the real method, unless you've stubbed it, and
 * every call is recorded so you can verify it.
 *
 * The when(spy.get(0)) trap: to build that stub, Java must first EVALUATE spy.get(0). On a spy, that
 * calls the REAL get(0), which throws IndexOutOfBoundsException on an empty list before Mockito gets
 * a chance. doReturn(x).when(spy).get(0) never calls the real method, so use the do... form with spies.
 *
 * Code smell: needing to spy on the class under test (to stub some of ITS OWN methods) usually means
 * it does too much. Split out the part you want to replace into its own dependency, and mock that.
 * Spies are fine for legacy code, or for verifying calls on a real object.
 *
 * Remember:
 * - Spy = real behaviour + recording + selective overrides.
 * - With spies, always stub with doReturn(...).when(spy).method(...).
 */
public final class Q6 {

    static class ReportGenerator {
        String generate() {
            return header() + " | " + body();
        }

        String header() {
            return "Report " + java.time.LocalDate.now();   // changes every day: awkward in tests
        }

        String body() {
            return "42 orders";
        }
    }

    @Test
    void spyOnAList() {
        List<String> list = spy(new ArrayList<>());
        list.add("one");                                        // real method
        assertEquals(1, list.size());                           // real state
        verify(list).add("one");                                // and recorded

        doReturn(100).when(list).size();                        // override just this method
        assertEquals(100, list.size());
        assertEquals("one", list.get(0));                       // everything else stays real
    }

    @Test
    void whenThenReturnCallsTheRealMethod() {
        List<String> empty = spy(new ArrayList<>());
        assertThrows(IndexOutOfBoundsException.class, () -> when(empty.get(0)).thenReturn("boom"));
        doReturn("works").when(empty).get(0);                   // no real call
        assertEquals("works", empty.get(0));
    }

    @Test
    void partialMockOfLegacyCode() {
        ReportGenerator generator = spy(new ReportGenerator());
        doReturn("Report 2026-01-01").when(generator).header();  // pin the changing part
        assertEquals("Report 2026-01-01 | 42 orders", generator.generate());
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.mockitoAgent(), Q6.class, args)) {
            return;
        }
        TestRunner.run(Q6.class);
    }
}
