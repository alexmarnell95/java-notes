package features.equalshashcode.examples;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Comparator: an order defined outside the class. You can have as many as you need.
 */
public final class ComparatorExample {

    record Product(String name, String category, double price) {
    }

    public static void main(String[] args) {
        List<Product> products = new ArrayList<>(List.of(
                new Product("Pen", "Office", 1.50),
                new Product("Laptop", "Tech", 999.00),
                new Product("Mouse", "Tech", 25.00),
                new Product("Desk", "Office", 150.00)));

        products.sort(Comparator.comparing(Product::name));                      // by one field
        System.out.println(products);

        products.sort(Comparator.comparingDouble(Product::price).reversed());    // descending
        System.out.println(products);

        products.sort(Comparator.comparing(Product::category)                    // by several fields
                .thenComparing(Comparator.comparingDouble(Product::price).reversed())); // reverse only price
        System.out.println(products);

        Comparator<String> byLength = Comparator.comparingInt(String::length);   // for a class you don't own
        List<String> words = new ArrayList<>(List.of("banana", "fig", "apple"));
        words.sort(byLength);
        System.out.println(words);                                               // [fig, apple, banana]
    }
}
