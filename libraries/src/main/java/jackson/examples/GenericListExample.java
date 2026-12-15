package jackson.examples;

import java.util.List;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Reading a JSON array into a List of records needs a TypeReference (generics are erased).
 */
public final class GenericListExample {

    record Score(String player, int points) {
    }

    public static void main(String[] args) {
        JsonMapper mapper = JsonMapper.builder().build();
        String json = "[{\"player\":\"ann\",\"points\":12},{\"player\":\"bo\",\"points\":9}]";

        List<Score> scores = mapper.readValue(json, new TypeReference<List<Score>>() { });
        System.out.println(scores.get(0).player() + " has " + scores.get(0).points());   // ann has 12
    }
}
