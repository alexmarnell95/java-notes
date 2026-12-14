package features.lambdas.questions.answers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Q10: Putting it together: strategies as lambdas.
 *
 * Each pricing rule is a STRATEGY: a swappable piece of behaviour. Before lambdas, each one needed its
 * own class (compare oop Q8/Q9). Now each is one line, and they can be stored in a map, chosen at runtime
 * and combined.
 *
 * Remember:
 * - A functional interface plus lambdas is the modern Strategy pattern. Keep the interface (PricingRule)
 *   for a meaningful name; the implementations are just lambdas.
 * - A default method on the interface (andThen here) lets rules be combined, just like Function.andThen.
 * - Use a class rather than a lambda when the behaviour needs state, several methods, or is long enough
 *   to deserve its own name and tests.
 */
public final class Q10 {

    record Item(String name, long pricePence, int quantity) {
    }

    @FunctionalInterface
    interface PricingRule {
        long total(List<Item> basket, long subtotal);

        default PricingRule andThen(PricingRule next) {
            return (basket, subtotal) -> next.total(basket, this.total(basket, subtotal));
        }
    }

    static long subtotal(List<Item> basket) {
        long total = 0;
        for (Item item : basket) {
            total += item.pricePence() * item.quantity();
        }
        return total;
    }

    public static void main(String[] args) {
        PricingRule none = (basket, subtotal) -> subtotal;
        PricingRule tenPercentOff = (basket, subtotal) -> subtotal * 90 / 100;
        PricingRule threeForTwo = (basket, subtotal) -> {
            long discount = 0;
            for (Item item : basket) {
                discount += (item.quantity() / 3) * item.pricePence(); // every 3rd item free
            }
            return subtotal - discount;
        };
        PricingRule fiverOffOverFifty = (basket, subtotal) -> subtotal > 5_000 ? subtotal - 500 : subtotal;

        Map<String, PricingRule> rules = new LinkedHashMap<>();
        rules.put("none", none);
        rules.put("10% off", tenPercentOff);
        rules.put("3 for 2", threeForTwo);
        rules.put("GBP 5 off over GBP 50", fiverOffOverFifty);
        rules.put("3 for 2, then GBP 5 off", threeForTwo.andThen(fiverOffOverFifty));

        List<Item> basket = List.of(new Item("socks", 800, 3), new Item("hat", 2_500, 1), new Item("scarf", 1_500, 1));
        long subtotal = subtotal(basket);
        for (Map.Entry<String, PricingRule> rule : rules.entrySet()) {
            System.out.printf("%-24s %6.2f%n", rule.getKey(), rule.getValue().total(basket, subtotal) / 100.0);
        }
    }
}
