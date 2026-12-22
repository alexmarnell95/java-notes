package features.modernjava.examples;

/**
 * Switch expressions: arrow labels, several labels per case, yield, and a value as the result.
 *
 * Arrows don't fall through, so no break is needed. A switch EXPRESSION must cover every possible value. For
 * an enum you can list every constant and leave out default. That's better: if someone adds a constant, the
 * compiler points at each switch that needs updating.
 */
public final class SwitchExpressionExample {

    enum Day { MON, TUE, WED, THU, FRI, SAT, SUN }

    static String kind(Day day) {
        return switch (day) {
            case SAT, SUN -> "weekend";
            case FRI -> {
                String s = "almost";
                yield s + " weekend";                    // yield returns a value from a block
            }
            case MON, TUE, WED, THU -> "weekday";        // every constant covered: no default
        };
    }

    static int daysOff(String contract) {
        return switch (contract) {
            case "full-time" -> 25;
            case "part-time" -> 15;
            default -> 0;                                // Strings have endless values, so default is required
        };
    }

    public static void main(String[] args) {
        System.out.println(kind(Day.MON) + ", " + kind(Day.FRI) + ", " + kind(Day.SUN)); // weekday, almost weekend, weekend
        System.out.println(daysOff("part-time"));        // 15
    }
}
