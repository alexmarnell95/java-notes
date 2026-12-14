package features.lambdas.questions.answers;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Q7: Composing functions.
 *
 * f.andThen(g) = run f FIRST, then g on its result:   x -> g(f(x))
 * f.compose(g) = run g FIRST, then f on its result:   x -> f(g(x))
 *
 * Remember:
 * - Predicate: and, or, negate, plus Predicate.not(p), which reads well in method references:
 *   filter(Predicate.not(String::isBlank)).
 * - Function: andThen, compose, and Function.identity() (x -> x).
 * - Consumer: andThen, to run two consumers one after the other.
 * - Composing small, named functions often reads better than one big lambda.
 */
public final class Q7 {

    record Product(String name, double price, boolean inStock) {
    }

    public static void main(String[] args) {
        List<Product> products = List.of(
                new Product("  pen ", 1.5, true),
                new Product(" laptop", 999, true),
                new Product("mug  ", 8, false));

        Predicate<Product> inStock = Product::inStock;
        Predicate<Product> cheap = p -> p.price() < 20;
        Predicate<Product> cheapAndInStock = inStock.and(cheap);
        Predicate<Product> notCheapAndInStock = cheapAndInStock.negate();

        Function<String, String> trim = String::trim;
        Function<String, String> label = trim.andThen(String::toUpperCase).andThen(s -> "ITEM: " + s);

        for (Product p : products) {
            System.out.println(label.apply(p.name()) + " | cheap & in stock: " + cheapAndInStock.test(p)
                    + " | opposite: " + notCheapAndInStock.test(p));
        }

        Function<Integer, Integer> plusOne = x -> x + 1;
        Function<Integer, Integer> timesTwo = x -> x * 2;
        System.out.println("plusOne.andThen(timesTwo)(3) = " + plusOne.andThen(timesTwo).apply(3)); // (3+1)*2 = 8
        System.out.println("plusOne.compose(timesTwo)(3) = " + plusOne.compose(timesTwo).apply(3)); // 3*2+1 = 7
    }
}
