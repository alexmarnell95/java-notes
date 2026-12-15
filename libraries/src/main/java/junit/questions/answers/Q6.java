package junit.questions.answers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import support.TestRunner;

/**
 * Q6: Testing code that uses time: injecting a Clock.
 *
 * Code that calls LocalDate.now() (or System.currentTimeMillis(), or new Random()) gives a different
 * result depending on WHEN the test runs. The weekend test would only pass on Saturdays and Sundays. You
 * can't control a hidden dependency.
 *
 * Fix: pass the dependency IN. The class takes a java.time.Clock, and calls LocalDate.now(clock). The
 * real app passes Clock.systemDefaultZone(), and tests pass Clock.fixed(...) for any date they like.
 * This is dependency injection (see spring), used here to make code TESTABLE.
 *
 * Remember:
 * - Hidden dependencies on time, randomness, the network or the file system make tests flaky.
 *   Inject them.
 * - java.time has Clock built in, for exactly this. Clock.fixed for tests, Clock.offset to move time.
 * - Code that's hard to test is usually telling you its design needs changing.
 */
public final class Q6 {

    static final class DiscountService {
        private final Clock clock;

        DiscountService(Clock clock) {
            this.clock = clock;
        }

        long priceInPence(long fullPrice) {
            DayOfWeek day = LocalDate.now(clock).getDayOfWeek();
            boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
            return weekend ? fullPrice * 90 / 100 : fullPrice;
        }
    }

    static Clock fixedAt(String date) {
        ZoneId zone = ZoneId.of("Europe/London");
        Instant instant = LocalDate.parse(date).atStartOfDay(zone).plusHours(12).toInstant();
        return Clock.fixed(instant, zone);
    }

    @Test
    void tenPercentOffOnSaturday() {
        DiscountService service = new DiscountService(fixedAt("2026-12-12"));   // a Saturday
        assertEquals(900, service.priceInPence(1000));
    }

    @Test
    void fullPriceOnMonday() {
        DiscountService service = new DiscountService(fixedAt("2026-12-14"));   // a Monday
        assertEquals(1000, service.priceInPence(1000));
    }

    public static void main(String[] args) {
        TestRunner.run(Q6.class);
        System.out.println("today, with the real clock: " + new DiscountService(Clock.systemDefaultZone()).priceInPence(1000));
    }
}
