package jackson.examples;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import tools.jackson.databind.json.JsonMapper;

/**
 * Rename a field, hide a field, skip nulls. java.time works without any setup in Jackson 3.
 */
public final class AnnotationsExample {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record Account(@JsonProperty("account_id") String id,
                   @JsonIgnore String pin,
                   String nickname,
                   LocalDate opened) {
    }

    public static void main(String[] args) {
        JsonMapper mapper = JsonMapper.builder().build();
        System.out.println(mapper.writeValueAsString(new Account("A-7", "1234", null, LocalDate.of(2025, 1, 31))));
        // {"account_id":"A-7","opened":"2025-01-31"}
    }
}
