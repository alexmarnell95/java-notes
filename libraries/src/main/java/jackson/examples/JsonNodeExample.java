package jackson.examples;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Reading values from JSON without a class, using the JsonNode tree.
 */
public final class JsonNodeExample {

    public static void main(String[] args) {
        JsonMapper mapper = JsonMapper.builder().build();
        JsonNode root = mapper.readTree("{\"order\":{\"id\":42,\"items\":[{\"sku\":\"pen\"},{\"sku\":\"ink\"}]}}");

        System.out.println(root.at("/order/id").asInt());                 // 42
        System.out.println(root.at("/order/items/1/sku").asString());     // ink
        System.out.println(root.path("order").path("customer").isMissingNode());   // true: no NullPointerException
    }
}
