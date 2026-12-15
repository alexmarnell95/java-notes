package jackson.questions.answers;

import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Q1: Objects to JSON and back.
 *
 * JSON (JavaScript Object Notation) is the standard text format for data in REST APIs and config files:
 *   {"name": "Alice", "age": 30, "tags": ["admin", "dev"]}
 * Jackson converts (data-binds) between JSON and Java objects:
 *   writeValueAsString(object)   SERIALISE: Java -> JSON
 *   readValue(json, Type.class)  DESERIALISE: JSON -> Java
 *
 * It matches JSON fields to RECORD COMPONENTS, or for ordinary classes to getters/setters and public
 * fields. Records work out of the box: no annotations, no setters needed.
 *
 * Create the mapper ONCE (e.g. a static final field, or a Spring bean) and reuse it. It's thread-safe,
 * and expensive to create because it caches what it learns about each class. In Jackson 3 mappers are
 * IMMUTABLE: you configure them with JsonMapper.builder(), and change one with mapper.rebuild().
 *
 * Remember:
 * - One shared JsonMapper per app. It's thread-safe.
 * - Jackson 3: package tools.jackson, JsonMapper.builder()...build(), and UNCHECKED exceptions
 *   (JacksonException extends RuntimeException). Jackson 2: com.fasterxml.jackson, new ObjectMapper(),
 *   checked IOExceptions.
 */
public final class Q1 {

    record Person(String name, int age, boolean admin) {
    }

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    public static void main(String[] args) {
        Person alice = new Person("Alice", 30, true);

        String json = MAPPER.writeValueAsString(alice);
        System.out.println(json);                         // {"name":"Alice","age":30,"admin":true}

        Person back = MAPPER.readValue(json, Person.class);
        System.out.println(back);                         // Person[name=Alice, age=30, admin=true]
        System.out.println("equal after round trip? " + back.equals(alice));      // true

        JsonMapper pretty = MAPPER.rebuild().enable(SerializationFeature.INDENT_OUTPUT).build();
        System.out.println(pretty.writeValueAsString(alice));
        // {
        //   "name" : "Alice",
        //   "age" : 30,
        //   "admin" : true
        // }
    }
}
