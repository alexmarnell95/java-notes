package features.streams.questions.answers;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Q10: Putting it together: sales report.
 *
 * Remember:
 * - Break a report into steps and name the intermediate results. One giant pipeline is hard to read and
 *   hard to debug.
 * - Streaming over map.entrySet() is the usual way to sort or filter a map you've just built.
 * - Collectors can be nested as deep as you need, e.g. groupingBy(region, groupingBy(product, summingInt(qty))).
 */
public final class Q10 {

    record Sale(String region, String product, int quantity, double unitPrice) {
        double revenue() {
            return quantity * unitPrice;
        }
    }

    public static void main(String[] args) {
        List<Sale> sales = List.of(
                new Sale("North", "Widget", 10, 2.5),
                new Sale("North", "Gadget", 3, 10.0),
                new Sale("North", "Widget", 5, 2.5),
                new Sale("South", "Gadget", 8, 10.0),
                new Sale("South", "Widget", 2, 2.5),
                new Sale("East", "Doohickey", 20, 1.0));

        // 1. revenue per region, sorted by region
        Map<String, Double> revenueByRegion = sales.stream()
                .collect(Collectors.groupingBy(Sale::region, TreeMap::new, Collectors.summingDouble(Sale::revenue)));
        System.out.println("revenue: " + revenueByRegion);

        // 2. best-selling product by quantity in each region
        Map<String, Map<String, Integer>> quantityByRegionAndProduct = sales.stream()
                .collect(Collectors.groupingBy(Sale::region, TreeMap::new,
                        Collectors.groupingBy(Sale::product, Collectors.summingInt(Sale::quantity))));
        quantityByRegionAndProduct.forEach((region, quantities) -> {
            String best = quantities.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElseThrow();
            System.out.println("best in " + region + ": " + best);
        });

        // 3. regions above the average region revenue
        double averageRevenue = revenueByRegion.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);
        List<String> aboveAverage = revenueByRegion.entrySet().stream()
                .filter(e -> e.getValue() > averageRevenue)
                .map(Map.Entry::getKey)
                .sorted(Comparator.naturalOrder())
                .toList();
        System.out.printf("average %.2f, above: %s%n", averageRevenue, aboveAverage);
    }
}
