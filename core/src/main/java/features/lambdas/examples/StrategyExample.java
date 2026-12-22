package features.lambdas.examples;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The strategy pattern with lambdas: each interchangeable rule is a lambda, kept in a Map by name. Adding a
 * rule is one line, with no new class and no if/else chain. andThen builds bigger rules from small ones.
 */
public final class StrategyExample {

    record Parcel(double weightKg, boolean express) {
    }

    @FunctionalInterface
    interface ShippingRule {
        long pence(Parcel parcel, long costSoFar);       // the cost after this rule

        default ShippingRule andThen(ShippingRule next) {
            return (parcel, cost) -> next.pence(parcel, pence(parcel, cost)); // our result goes into `next`
        }
    }

    public static void main(String[] args) {
        ShippingRule byWeight = (parcel, cost) -> cost + Math.round(parcel.weightKg() * 100);
        ShippingRule expressFee = (parcel, cost) -> parcel.express() ? cost + 500 : cost;
        ShippingRule capped = (_, cost) -> Math.min(cost, 1_000);

        Map<String, ShippingRule> rules = new LinkedHashMap<>();  // keeps the order they were added
        rules.put("by weight", byWeight);
        rules.put("express fee", expressFee);
        rules.put("everything, capped", byWeight.andThen(expressFee).andThen(capped));

        Parcel parcel = new Parcel(3.5, true);
        long base = 300;
        rules.forEach((name, rule) ->
                System.out.printf("%-20s £%.2f%n", name, rule.pence(parcel, base) / 100.0));
        // by weight            £6.50
        // express fee          £8.00
        // everything, capped   £10.00
    }
}
