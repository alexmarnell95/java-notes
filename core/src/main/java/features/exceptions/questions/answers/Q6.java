package features.exceptions.questions.answers;

import java.util.Map;

/**
 * Q6: Wrapping exceptions (chaining).
 *
 * The repository turns a low-level NumberFormatException into a DataAccessException, which is what its
 * callers understand, but keeps the original as the CAUSE. The stack trace then shows both:
 *   DataAccessException: could not load user bob
 *       at ...
 *   Caused by: java.lang.NumberFormatException: For input string: "thirty"
 *
 * Remember:
 * - Always pass the original exception as the cause: new MyException("message", e). Losing it throws
 *   away the most useful debugging information.
 * - Wrap when you cross a layer boundary, so callers aren't exposed to implementation details. They
 *   shouldn't need to know you store ages as strings.
 * - Read stack traces from the top, then jump to the LAST "Caused by". That's usually the root problem.
 */
public final class Q6 {

    static final class DataAccessException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        DataAccessException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    record User(String id, int age) {
    }

    static final class UserRepository {
        private final Map<String, String> ages = Map.of("alice", "30", "bob", "thirty");

        User load(String id) {
            try {
                return new User(id, Integer.parseInt(ages.get(id)));
            } catch (NumberFormatException e) {
                throw new DataAccessException("could not load user " + id, e); // keep e as the cause
            }
        }
    }

    public static void main(String[] args) {
        UserRepository repository = new UserRepository();
        System.out.println(repository.load("alice"));
        try {
            repository.load("bob");
        } catch (DataAccessException e) {
            System.out.println("message: " + e.getMessage());
            System.out.println("cause:   " + e.getCause());
            e.printStackTrace(System.out); // look for the "Caused by:" line
        }
    }
}
