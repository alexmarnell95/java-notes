package jackson.questions.answers;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Q4: Unknown, missing and null fields.
 *
 * With the default Jackson 3 mapper:
 *   EXTRA field in the JSON           IGNORED (FAIL_ON_UNKNOWN_PROPERTIES is off by default in Jackson 3)
 *   MISSING String / object field     null
 *   MISSING or null for an int        ERROR (FAIL_ON_NULL_FOR_PRIMITIVES is on), because an int can't be
 *                                     null, and silently using 0 hides bugs
 *   MISSING Integer field             null
 *
 * Jackson 2 was the other way round for the first and third: unknown fields FAILED (so APIs broke
 * whenever the other side added a field, and everyone added
 * @JsonIgnoreProperties(ignoreUnknown = true)), and null for an int quietly became 0.
 *
 * Strict mode: enable FAIL_ON_UNKNOWN_PROPERTIES to catch typos in config files or requests you
 * control. By default, a typo in an OPTIONAL field ("discont") is silently ignored, and the value lost.
 * Leave it off for responses from other services, so they can add fields
 * without breaking you.
 *
 * Remember:
 * - Jackson 3 defaults: unknown fields ignored, null/missing primitives fail, java.time built in,
 *   bean properties sorted alphabetically.
 * - Use primitives (int) for required numbers and wrappers (Integer) for optional ones.
 *   Validate other required fields yourself, e.g. in the record's compact constructor.
 */
public final class Q4 {

    record Item(String name, int quantity, Integer discount) {
        Item {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("name is required");
            }
        }
    }

    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private static final JsonMapper STRICT = MAPPER.rebuild().enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();

    static void tryRead(String label, JsonMapper mapper, String json) {
        try {
            System.out.println(label + " -> " + mapper.readValue(json, Item.class));
        } catch (JacksonException e) {
            System.out.println(label + " -> " + e.getClass().getSimpleName() + ": " + e.getOriginalMessage().lines().findFirst().orElse(""));
        }
    }

    public static void main(String[] args) {
        tryRead("extra field     ", MAPPER, "{\"name\":\"pen\",\"quantity\":2,\"colour\":\"blue\"}");
        // Item[name=pen, quantity=2, discount=null]
        tryRead("missing Integer ", MAPPER, "{\"name\":\"pen\",\"quantity\":2}");
        // Item[name=pen, quantity=2, discount=null]
        tryRead("missing int     ", MAPPER, "{\"name\":\"pen\"}");
        // MismatchedInputException: Cannot map `null` into type `int` ...
        tryRead("missing name    ", MAPPER, "{\"quantity\":2}");
        // ValueInstantiationException: ... name is required
        tryRead("typo, default   ", MAPPER, "{\"name\":\"pen\",\"quantity\":2,\"discont\":10}");
        // Item[name=pen, quantity=2, discount=null]   the discount is silently lost!
        tryRead("typo, strict    ", STRICT, "{\"name\":\"pen\",\"quantity\":2,\"discont\":10}");
        // UnrecognizedPropertyException: Unrecognized property "discont" ...
    }
}
