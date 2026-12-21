package features.generics.questions.answers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Q11: Generic interfaces.
 *
 * One interface and one implementation work for any entity type and any id type. Spring Data's
 * CrudRepository<T, ID> is built exactly like this.
 *
 * Remember:
 * - An implementation can keep the type parameters (class InMemoryRepository<T, ID> implements
 *   Repository<T, ID>) or fix them (class UserRepository implements Repository<User, String>).
 * - Return Optional<T> from "find" methods, instead of null, when the result may be missing.
 * - Function<T, ID> is a generic functional interface: "something that turns a T into an ID".
 *   (See the lambdas topic.)
 */
public final class Q11 {

    interface Repository<T, ID> {
        void save(T entity);

        Optional<T> findById(ID id);

        List<T> findAll();
    }

    static final class InMemoryRepository<T, ID> implements Repository<T, ID> {
        private final Map<ID, T> store = new LinkedHashMap<>();
        private final Function<T, ID> idExtractor;

        InMemoryRepository(Function<T, ID> idExtractor) {
            this.idExtractor = idExtractor;
        }

        @Override
        public void save(T entity) {
            store.put(idExtractor.apply(entity), entity);
        }

        @Override
        public Optional<T> findById(ID id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<T> findAll() {
            return new ArrayList<>(store.values());
        }
    }

    record User(String username, String email) {
    }

    public static void main(String[] args) {
        Repository<User, String> users = new InMemoryRepository<>(User::username);
        users.save(new User("alice", "alice@example.com"));
        users.save(new User("bob", "bob@example.com"));

        System.out.println(users.findById("alice"));  // Optional[User[...]]
        System.out.println(users.findById("carol"));  // Optional.empty
        System.out.println(users.findAll().size() + " users");
    }
}
