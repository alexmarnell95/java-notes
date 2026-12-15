package jackson.questions.answers;

import java.util.List;
import java.util.Map;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Q2: Lists, maps and generic types.
 *
 * Generics are ERASED at runtime (see generics): List.class is just "a List of something". So
 * readValue(json, List.class) can't know you wanted Orders. It builds a List of LinkedHashMaps (JSON
 * objects with nothing to map them to), and your code fails later with a ClassCastException.
 *
 * TypeReference fixes it: new TypeReference<List<Order>>() {} creates an anonymous SUBCLASS, and a
 * subclass DOES keep its generic supertype in the class file, so Jackson can read the full type
 * List<Order>. This is the "super type token" pattern.
 *
 * Remember:
 * - Generic types (List<T>, Map<K, V>, Response<T>) -> new TypeReference<...>() {}  (note the {}).
 * - Or wrap the list in a record (record Orders(List<Order> orders)), which needs no TypeReference.
 * - JSON objects are read into LinkedHashMap when there's no class: keys keep their order.
 */
public final class Q2 {

    record Order(String id, String product, int quantity) {
    }

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    public static void main(String[] args) {
        String json = """
                [ {"id": "O-1", "product": "pen",  "quantity": 3},
                  {"id": "O-2", "product": "book", "quantity": 1} ]
                """;

        List<?> raw = MAPPER.readValue(json, List.class);
        System.out.println("List.class element type: " + raw.get(0).getClass().getSimpleName());   // LinkedHashMap

        List<Order> orders = MAPPER.readValue(json, new TypeReference<List<Order>>() { });
        System.out.println("TypeReference element type: " + orders.get(0).getClass().getSimpleName()); // Order
        System.out.println(orders.get(1).product());                                         // book

        Map<String, Integer> stock = MAPPER.readValue("{\"pen\": 40, \"book\": 7}", new TypeReference<Map<String, Integer>>() { });
        System.out.println(stock);                                                           // {pen=40, book=7}

        System.out.println(MAPPER.writeValueAsString(orders));    // lists and maps write without help
    }
}
