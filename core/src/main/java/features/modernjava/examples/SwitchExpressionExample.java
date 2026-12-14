package features.modernjava.examples;

/**
 * Switch expressions: arrow labels, several labels per case, yield, and a value as the result.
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
            default -> "weekday";
        };
    }

    public static void main(String[] args) {
        System.out.println(kind(Day.MON) + ", " + kind(Day.FRI) + ", " + kind(Day.SUN));
    }
}
