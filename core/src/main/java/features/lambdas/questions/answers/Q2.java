package features.lambdas.questions.answers;

/**
 * Q2: Writing a functional interface.
 *
 * @FunctionalInterface asks the compiler to check that the interface has exactly ONE abstract method.
 * If someone later adds a second one, it fails to compile instead of silently breaking every lambda.
 * It's optional: any single-abstract-method interface works with lambdas. But it documents the intent.
 *
 * Remember:
 * - Functional interface = exactly one ABSTRACT method. Default and static methods don't count, and
 *   neither do methods that Object already has (like equals).
 * - Check java.util.function before writing your own: this Calculator is really IntBinaryOperator. A
 *   custom interface is worthwhile when a domain name ("Calculator", "PricingRule") makes code clearer.
 */
public final class Q2 {

    @FunctionalInterface
    interface Calculator {
        int apply(int a, int b);
    }

    static int compute(Calculator calculator, int a, int b) {
        return calculator.apply(a, b);
    }

    public static void main(String[] args) {
        Calculator add = (a, b) -> a + b;
        Calculator subtract = (a, b) -> a - b;
        Calculator multiply = (a, b) -> a * b;

        System.out.println(compute(add, 6, 3));       // 9
        System.out.println(compute(subtract, 6, 3));  // 3
        System.out.println(compute(multiply, 6, 3));  // 18
        System.out.println(compute((a, b) -> a % b, 7, 3)); // 1: a lambda passed straight in
    }
}
