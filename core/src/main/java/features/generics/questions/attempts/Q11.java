package features.generics.questions.attempts;

import java.util.*;
import java.util.function.Function;

public class Q11 {
  interface Repository<T, ID> {
    void save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();
  }

  static final class InMemoryRepository<T, ID> implements Repository<T, ID> {
    Map<ID, T> map = new HashMap<>();
    Function<T, ID> idExtractor; // takes a T and returns ID

    InMemoryRepository(Function<T, ID> idExtractor) {
      this.idExtractor = idExtractor;
    }

    @Override
    public void save(T entity) {
      map.put(idExtractor.apply(entity), entity);
    }

    @Override
    public Optional<T> findById(ID id) {
      return Optional.ofNullable(map.get(id));
    }

    @Override
    public List<T> findAll() {
      return new ArrayList<>(map.values());
    }
  }

  record User(String username, String email){}

  static void main() {
    Repository<User, String> users = new InMemoryRepository<>(User::username);
    users.save(new User("Alex", "Alex email"));
    users.save(new User("Bob", "Bob email"));
    User user = new User("Lil", "Cat's don't have emails");
    user.username();

    System.out.println(users.findById("Alex"));
    System.out.println(users.findById("Simon"));
    System.out.println("Bob");
    System.out.println(users.findAll().size());
  }
}
