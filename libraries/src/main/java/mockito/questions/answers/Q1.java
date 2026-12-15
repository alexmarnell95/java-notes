package mockito.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import support.JvmFlags;
import support.TestRunner;

/**
 * Q1: Mocks, stubs, spies and fakes.
 *
 * TEST DOUBLE: anything standing in for a real dependency in a test.
 *   STUB  returns canned answers ("the temperature is 35").
 *   MOCK  a stub that also RECORDS calls, so you can verify how it was used. Mockito's mock() does both.
 *   SPY   wraps a REAL object: real behaviour, except for what you override (Q6).
 *   FAKE  a simple working implementation, e.g. an in-memory repository instead of a database.
 *
 * Why: the real WeatherService calls the internet. It's slow, flaky, costs money, and you can't make it
 * return "35 degrees" on demand. A mock is instant and fully controlled, so the test checks only
 * WeatherAlert's logic.
 *
 * Remember:
 * - mock(Type.class) -> when(mock.method(args)).thenReturn(value) -> run the code -> verify(mock).method(args).
 * - Mock DEPENDENCIES of the class under test, never the class under test itself.
 * - Mockito can mock interfaces and (non-final, or with the inline mock maker, even final) classes.
 */
public final class Q1 {

    interface WeatherService {
        int temperatureIn(String city);
    }

    static final class WeatherAlert {
        private final WeatherService weather;

        WeatherAlert(WeatherService weather) {
            this.weather = weather;
        }

        String check(String city) {
            int t = weather.temperatureIn(city);
            return t >= 30 ? "heat warning for " + city : "no alert";
        }
    }

    @Test
    void warnsWhenHot() {
        WeatherService weather = mock(WeatherService.class);           // a fake WeatherService
        when(weather.temperatureIn("Madrid")).thenReturn(35);           // stub: canned answer

        String result = new WeatherAlert(weather).check("Madrid");

        assertEquals("heat warning for Madrid", result);
        verify(weather).temperatureIn("Madrid");                       // it really asked, once
    }

    @Test
    void noAlertWhenMild() {
        WeatherService weather = mock(WeatherService.class);
        when(weather.temperatureIn("London")).thenReturn(18);
        assertEquals("no alert", new WeatherAlert(weather).check("London"));
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.mockitoAgent(), Q1.class, args)) {
            return;
        }
        TestRunner.run(Q1.class);
    }
}
