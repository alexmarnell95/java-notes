package features.modernjava.examples;

/**
 * A sealed interface whose records contain more of the same type is a tree, and a recursive switch walks it.
 * Each method follows the same shape: handle the simple cases directly, and for the others call yourself on
 * the parts. Here: true/false rules such as "sunny and not (windy or cold)".
 */
public final class RecursiveSealedExample {

    sealed interface Rule permits Fact, Not, And, Or {
    }

    record Fact(boolean value) implements Rule {
    }

    record Not(Rule rule) implements Rule {
    }

    record And(Rule left, Rule right) implements Rule {
    }

    record Or(Rule left, Rule right) implements Rule {
    }

    static boolean eval(Rule rule) {
        return switch (rule) {
            case Fact(var value) -> value;                        // base case
            case Not(var inner) -> !eval(inner);                  // work out the part, then combine
            case And(var l, var r) -> eval(l) && eval(r);
            case Or(var l, var r) -> eval(l) || eval(r);
        };
    }

    static String show(Rule rule) {
        return switch (rule) {
            case Fact(var value) -> String.valueOf(value);
            case Not(var inner) -> "!" + bracketed(inner);
            case And(var l, var r) -> bracketed(l) + " & " + bracketed(r);
            case Or(var l, var r) -> show(l) + " | " + show(r);   // the loosest operator: never needs brackets inside
        };
    }

    /** Brackets only around an operator that binds less tightly than the one it's inside. */
    private static String bracketed(Rule rule) {
        return rule instanceof Or || rule instanceof And ? "(" + show(rule) + ")" : show(rule);
    }

    /** Simplify the parts FIRST, then look for a pattern in the result. Returns new records. */
    static Rule simplify(Rule rule) {
        return switch (rule) {
            case Fact f -> f;
            case Not(var inner) -> switch (simplify(inner)) {
                case Not(var original) -> original;               // !!x -> x
                case Fact(var value) -> new Fact(!value);
                case Rule other -> new Not(other);
            };
            case And(var l, var r) -> {
                Rule left = simplify(l);
                Rule right = simplify(r);
                if (left.equals(new Fact(true))) {                // true & x -> x. Records compare by value
                    yield right;
                }
                yield right.equals(new Fact(true)) ? left : new And(left, right);
            }
            case Or(var l, var r) -> new Or(simplify(l), simplify(r));
        };
    }

    public static void main(String[] args) {
        Rule rule = new And(new Fact(true), new Not(new Or(new Fact(false), new Fact(false))));
        System.out.println(show(rule) + " = " + eval(rule));      // true & !(false | false) = true
        System.out.println(show(simplify(rule)));                 // !(false | false)
        System.out.println(simplify(new Not(new Not(new Fact(true))))); // Fact[value=true]
    }
}
