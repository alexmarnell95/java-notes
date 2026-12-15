package jackson.examples;

import tools.jackson.databind.json.JsonMapper;

/**
 * A record to JSON and back, with one shared, thread-safe JsonMapper.
 */
public final class RoundTripExample {

    record Product(String sku, String name, long pricePence) {
    }

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    public static void main(String[] args) {
        String json = MAPPER.writeValueAsString(new Product("P-1", "Pen", 150));
        System.out.println(json);                                    // {"sku":"P-1","name":"Pen","pricePence":150}

        Product product = MAPPER.readValue(json, Product.class);
        System.out.println(product);                                 // Product[sku=P-1, name=Pen, pricePence=150]
    }
}
