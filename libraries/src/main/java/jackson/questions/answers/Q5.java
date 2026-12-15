package jackson.questions.answers;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Q5: The tree model: JsonNode.
 *
 * mapper.readTree(json) gives a tree of JsonNodes, with no class needed.
 *   node.get("name")      the child, or null if it's missing (careful: NullPointerException next)
 *   node.path("name")     the child, or a MissingNode if it's missing. Never null, so chains are safe.
 *   node.at("/a/b/0")     a JSON Pointer: walk a path in one go (array indexes are numbers)
 *   asString(), asInt()   convert, with a default for missing values. In Jackson 3, asText() was
 *                         renamed asString().
 * Build or change JSON with mapper.createObjectNode(), put(...), putArray(...), add(...).
 *
 * Good for: picking a few values out of a big or unfamiliar response, JSON whose shape varies,
 * patching a document, and quick scripts and tests. Classes (records) are better for data your code
 * really works with: type-safe, and self-documenting.
 *
 * Remember:
 * - path() + at() never return null. Prefer them to get() for nested reads.
 * - mapper.treeToValue(node, Type.class) converts part of a tree into a record.
 */
public final class Q5 {

    record Address(String city, String postcode) {
    }

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    public static void main(String[] args) {
        String json = """
                {"user": {"name": "Alice",
                          "address": {"city": "Leeds", "postcode": "LS1 4AP"},
                          "roles": ["admin", "dev"]},
                 "version": 3}
                """;
        JsonNode root = MAPPER.readTree(json);

        System.out.println(root.get("user").get("name").asString());       // Alice
        System.out.println(root.at("/user/address/city").asString());      // Leeds
        System.out.println(root.at("/user/roles/1").asString());           // dev
        System.out.println(root.path("user").path("phone").isMissingNode()); // true: no exception
        System.out.println(root.path("version").asInt() + 1);               // 4
        System.out.println(root.get("missing"));                            // null

        Address address = MAPPER.treeToValue(root.at("/user/address"), Address.class);
        System.out.println(address);                                        // Address[city=Leeds, postcode=LS1 4AP]

        ObjectNode patched = (ObjectNode) root.deepCopy();
        ObjectNode user = (ObjectNode) patched.get("user");
        user.put("name", "Alice Smith");
        ((ArrayNode) user.get("roles")).add("ops");
        patched.put("version", 4);
        System.out.println(MAPPER.writeValueAsString(patched));

        ObjectNode built = MAPPER.createObjectNode();
        built.put("event", "login").putArray("ips").add("10.0.0.1").add("10.0.0.2");
        System.out.println(built);                                          // {"event":"login","ips":["10.0.0.1","10.0.0.2"]}
    }
}
