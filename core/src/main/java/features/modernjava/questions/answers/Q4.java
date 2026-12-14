package features.modernjava.questions.answers;

/**
 * Q4: Switch expressions.
 *
 * A switch EXPRESSION produces a value. With arrow labels (case X ->) there's no fall-through, so no
 * break is needed, and one case can list several labels (case A, B, C ->).
 *
 * No default is needed because the switch covers EVERY Month constant, and the compiler checks this
 * ("exhaustive"). If someone adds a new constant to the enum later, this switch stops compiling, which
 * is exactly what you want. A default case would hide that.
 *
 * Remember:
 * - Arrow form: no fall-through, no break. The old colon form still falls through.
 * - A block body uses yield to produce the value: case X -> { ...; yield value; }
 * - A switch expression must be exhaustive. For an enum or sealed type, listing every case is enough.
 *   Otherwise you need a default.
 */
public final class Q4 {

    enum Month { JAN, FEB, MAR, APR, MAY, JUN, JUL, AUG, SEP, OCT, NOV, DEC }

    static int daysIn(Month month) {
        return switch (month) {
            case APR, JUN, SEP, NOV -> 30;
            case FEB -> {
                System.out.println("  (ignoring leap years)");
                yield 28;
            }
            case JAN, MAR, MAY, JUL, AUG, OCT, DEC -> 31;
        };
    }

    public static void main(String[] args) {
        for (Month m : new Month[] {Month.JAN, Month.FEB, Month.SEP}) {
            System.out.println(m + ": " + daysIn(m));
        }
    }
}
