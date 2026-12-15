package jackson.questions.answers;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import tools.jackson.databind.json.JsonMapper;

/**
 * Q3: Annotations: renaming, ignoring and formatting fields.
 *
 *   @JsonProperty("user_name")         the JSON name differs from the Java name
 *   @JsonIgnore                        never written or read. Passwords, internal or derived fields.
 *   @JsonInclude(NON_NULL)             leave out null fields (on a class, field, or the whole mapper)
 *   @JsonFormat(pattern = "dd/MM/yyyy") a custom date format, when an API needs one
 *
 * java.time is BUILT IN to Jackson 3, written as ISO-8601 strings: LocalDate "2026-12-15", Instant
 * "2026-12-15T09:30:00Z". In Jackson 2 you had to register JavaTimeModule, and dates were written as
 * numbers (timestamps) by default.
 *
 * Remember:
 * - Annotations are still in com.fasterxml.jackson.annotation, even in Jackson 3.
 * - @JsonIgnore on secrets, but don't rely on it alone for security. Use a separate DTO (a record with
 *   only the public fields) for API responses.
 * - Use ISO dates in APIs. Only add @JsonFormat when you must match someone else's format.
 */
public final class Q3 {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record User(
            @JsonProperty("user_name") String userName,
            @JsonIgnore String password,
            String nickname,
            LocalDate joined,
            Instant lastLogin,
            @JsonFormat(pattern = "dd/MM/yyyy") LocalDate birthday,
            BigDecimal balance) {
    }

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    public static void main(String[] args) {
        User user = new User("alice", "s3cret!", null, LocalDate.of(2024, 3, 1),
                Instant.parse("2026-12-15T09:30:00Z"), LocalDate.of(1995, 7, 20), new BigDecimal("12.50"));

        String json = MAPPER.writeValueAsString(user);
        System.out.println(json);
        // {"user_name":"alice","joined":"2024-03-01","lastLogin":"2026-12-15T09:30:00Z","birthday":"20/07/1995","balance":12.50}
        // no password, and no nickname (it's null)

        User back = MAPPER.readValue(json, User.class);
        System.out.println(back.userName() + ", born " + back.birthday() + ", password " + back.password());
        // alice, born 1995-07-20, password null
    }
}
