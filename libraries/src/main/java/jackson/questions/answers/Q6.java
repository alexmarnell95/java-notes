package jackson.questions.answers;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.util.List;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Q6: Polymorphic types with a sealed interface.
 *
 * Writing a List<Shape> is easy, but reading it back is not: the JSON {"radius": 2.0} doesn't say which
 * class to create. So the JSON needs a TYPE field:
 *   @JsonTypeInfo(use = Id.NAME, property = "type")  write and read a "type" property holding a name
 *   @JsonSubTypes({@Type(value = Circle.class, name = "circle"), ...})  the names and their classes
 *
 * With a SEALED interface (modernjava), the compiler also knows every possible subtype. A switch with
 * record patterns over the result needs no default branch, and fails to compile if a new shape is added
 * but not handled.
 *
 * Remember:
 * - Use Id.NAME with explicit, short names, not Id.CLASS. Class names in JSON leak your package
 *   structure, and accepting ANY class name from untrusted JSON has been a source of serious security
 *   bugs (deserialization gadgets). Jackson 3 blocks most of these by default.
 * - sealed interface + records + @JsonTypeInfo/@JsonSubTypes is the modern way to model "one of these" in JSON.
 */
public final class Q6 {

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
    @JsonSubTypes({
            @JsonSubTypes.Type(value = Circle.class, name = "circle"),
            @JsonSubTypes.Type(value = Rectangle.class, name = "rectangle")
    })
    sealed interface Shape permits Circle, Rectangle {
    }

    record Circle(double radius) implements Shape {
    }

    record Rectangle(double width, double height) implements Shape {
    }

    static double area(Shape shape) {
        return switch (shape) {
            case Circle(double r) -> Math.PI * r * r;
            case Rectangle(double w, double h) -> w * h;
        };
    }

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    public static void main(String[] args) {
        List<Shape> shapes = List.of(new Circle(1.0), new Rectangle(2.0, 3.0));

        String json = MAPPER.writerFor(new TypeReference<List<Shape>>() { }).writeValueAsString(shapes);
        System.out.println(json);
        // [{"type":"circle","radius":1.0},{"type":"rectangle","width":2.0,"height":3.0}]

        List<Shape> back = MAPPER.readValue(json, new TypeReference<List<Shape>>() { });
        for (Shape shape : back) {
            System.out.printf("%s area %.2f%n", shape, area(shape));
        }
        // Circle[radius=1.0] area 3.14
        // Rectangle[width=2.0, height=3.0] area 6.00
    }
}
