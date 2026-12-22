package features.reflection.examples;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;

/**
 * Reading any record's parts with getRecordComponents(): each has a name, a type, an accessor method and
 * annotations, in the order they were declared. A recursive method can then turn any nested data into text.
 * Here: indented "key: value" lines, similar to YAML.
 */
public final class RecordComponentsExample {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.RECORD_COMPONENT)
    @interface Label {
        String value();
    }

    record Author(String name, boolean alive) {
    }

    record Book(@Label("book-title") String title, int pages, Author author, List<String> tags, String notes) {
    }

    static String describe(Object value, String indent) throws ReflectiveOperationException {
        return switch (value) {                                          // decide by the value's actual type
            case null -> "-";
            case String s -> "'" + s + "'";
            case List<?> list -> {
                List<String> parts = new ArrayList<>();
                for (Object item : list) {
                    parts.add(describe(item, indent));                   // recursive: a list can hold anything
                }
                yield String.join(" + ", parts);
            }
            case Record r -> {
                StringBuilder text = new StringBuilder();
                for (RecordComponent component : r.getClass().getRecordComponents()) {
                    Label label = component.getAnnotation(Label.class);
                    String name = label == null ? component.getName() : label.value();
                    Method accessor = component.getAccessor();
                    accessor.setAccessible(true);                        // the record itself may not be public
                    text.append('\n').append(indent).append(name).append(": ")
                            .append(describe(accessor.invoke(r), indent + "  "));
                }
                yield text.toString();
            }
            default -> String.valueOf(value);                            // numbers and booleans
        };
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Book book = new Book("Emma", 474, new Author("Jane Austen", false), List.of("classic", "comedy"), null);
        System.out.println(describe(book, "").strip());
        // book-title: 'Emma'
        // pages: 474
        // author:
        //   name: 'Jane Austen'
        //   alive: false
        // tags: 'classic' + 'comedy'
        // notes: -
    }
}
