package features.modernjava.questions.answers;

/**
 * Q10: Putting it together: an expression evaluator.
 *
 * The data (records), the closed set of cases (sealed interface) and the operations (pattern-matching
 * switches) are kept separate. Adding a new OPERATION is easy: write one more switch. Adding a new
 * CASE makes the compiler point at every switch that needs updating.
 *
 * Remember:
 * - This "data-oriented programming" style (sealed + records + pattern matching) suits data whose
 *   shape is fixed: ASTs, messages, events, results. Classic OOP (polymorphic methods on each class)
 *   suits behaviour that varies per type and a set of types that keeps growing.
 * - Recursion falls out naturally: each case handles its own level and recurses into its children.
 */
public final class Q10 {

    sealed interface Expr permits Num, Add, Mul, Neg {
    }

    record Num(double value) implements Expr {
    }

    record Add(Expr left, Expr right) implements Expr {
    }

    record Mul(Expr left, Expr right) implements Expr {
    }

    record Neg(Expr operand) implements Expr {
    }

    static double eval(Expr e) {
        return switch (e) {
            case Num n -> n.value();
            case Add(var l, var r) -> eval(l) + eval(r);
            case Mul(var l, var r) -> eval(l) * eval(r);
            case Neg(var x) -> -eval(x);
        };
    }

    static String show(Expr e) {
        return switch (e) {
            case Num(var v) -> v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v);
            case Add(var l, var r) -> show(l) + " + " + show(r);
            case Mul(var l, var r) -> wrap(l) + " * " + wrap(r);
            case Neg(var x) -> "-" + wrap(x);
        };
    }

    private static String wrap(Expr e) { // brackets only around additions
        return e instanceof Add ? "(" + show(e) + ")" : show(e);
    }

    static Expr simplify(Expr e) {
        return switch (e) {
            case Mul(var l, Num(var v)) when v == 1 -> simplify(l);
            case Add(var l, Num(var v)) when v == 0 -> simplify(l);
            case Neg(Neg(var x)) -> simplify(x);
            case Add(var l, var r) -> new Add(simplify(l), simplify(r));
            case Mul(var l, var r) -> new Mul(simplify(l), simplify(r));
            case Neg(var x) -> new Neg(simplify(x));
            case Num n -> n;
        };
    }

    public static void main(String[] args) {
        Expr e = new Mul(new Add(new Num(2), new Num(3)), new Neg(new Num(4)));
        System.out.println(show(e) + " = " + eval(e));               // (2 + 3) * -4 = -20.0

        Expr messy = new Add(new Mul(new Neg(new Neg(new Num(7))), new Num(1)), new Num(0));
        System.out.println(show(messy) + "  simplifies to  " + show(simplify(messy))); // ... to 7
    }
}
