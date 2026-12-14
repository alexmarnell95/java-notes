package features.reflection.questions.answers;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.RecordComponent;
import java.util.List;

/**
 * Q10: Putting it together: records to JSON.
 *
 * getRecordComponents() lists a record's components in declaration order. Each gives its name, its
 * annotations, and its accessor Method. Recursion handles nested records and lists. This is a tiny
 * version of what Jackson does.
 *
 * Remember:
 * - Records are ideal for reflection-based mapping: the components are the complete, ordered state,
 *   and the accessors are always public.
 * - The annotation must allow RECORD_COMPONENT as its target to be placed on a component.
 * - Escape strings properly in JSON (quotes, backslashes, control characters). Real libraries handle
 *   many more cases: dates, maps, enums, cycles, and null policies.
 */
public final class Q10 {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.RECORD_COMPONENT)
    @interface JsonName {
        String value();
    }

    record Address(String street, String city) {
    }

    record Customer(@JsonName("customer_id") long id, String name, boolean active, Address address,
                    List<String> tags, String nickname) {
    }

    static String toJson(Object value) throws ReflectiveOperationException {
        if (value == null) {
            return "null";
        }
        if (value instanceof String s) {
            return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        if (value instanceof List<?> list) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                sb.append(i > 0 ? "," : "").append(toJson(list.get(i)));
            }
            return sb.append("]").toString();
        }
        if (value.getClass().isRecord()) {
            StringBuilder sb = new StringBuilder("{");
            RecordComponent[] components = value.getClass().getRecordComponents();
            for (int i = 0; i < components.length; i++) {
                RecordComponent c = components[i];
                JsonName rename = c.getAnnotation(JsonName.class);
                String key = rename != null ? rename.value() : c.getName();
                Object componentValue = c.getAccessor().invoke(value);
                sb.append(i > 0 ? "," : "").append("\"").append(key).append("\":").append(toJson(componentValue));
            }
            return sb.append("}").toString();
        }
        throw new IllegalArgumentException("unsupported type: " + value.getClass().getName());
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Customer customer = new Customer(42, "Alice \"Al\" Smith", true,
                new Address("1 High St", "London"), List.of("vip", "early"), null);
        System.out.println(toJson(customer));
        System.out.println(toJson(List.of(new Address("a", "b"), new Address("c", "d"))));
    }
}
