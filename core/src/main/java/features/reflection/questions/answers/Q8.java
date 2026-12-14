package features.reflection.questions.answers;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Constructor;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Q8: A mini dependency-injection container.
 *
 * To build a class: find its @Inject constructor, recursively build an instance of each parameter type,
 * then call the constructor with them. Each instance is cached, so everything is a singleton. A stack of
 * the classes currently being built detects cycles (A needs B, which needs A).
 *
 * This is the core of what Spring's ApplicationContext does: @Component marks the classes, and
 * constructor injection works exactly like this. Spring adds scanning, interfaces bound to
 * implementations, scopes, configuration, and much more.
 *
 * Remember:
 * - DEPENDENCY INJECTION: a class declares what it needs (in its constructor) instead of creating it
 *   with `new`. That makes it easy to test (pass in fakes) and keeps classes loosely coupled.
 * - Prefer CONSTRUCTOR injection: dependencies can be final, are visibly required, and cycles are
 *   caught immediately.
 * - Singleton scope is the default in Spring too. One instance per container.
 */
public final class Q8 {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.CONSTRUCTOR)
    @interface Inject {
    }

    public static class Database {
        @Inject
        public Database() {
            System.out.println("  creating Database");
        }
    }

    public static class OrderRepository {
        final Database db;

        @Inject
        public OrderRepository(Database db) {
            this.db = db;
            System.out.println("  creating OrderRepository");
        }
    }

    public static class Notifier {
        @Inject
        public Notifier() {
            System.out.println("  creating Notifier");
        }
    }

    public static class OrderService {
        final OrderRepository repository;
        final Notifier notifier;

        @Inject
        public OrderService(OrderRepository repository, Notifier notifier) {
            this.repository = repository;
            this.notifier = notifier;
            System.out.println("  creating OrderService");
        }
    }

    public static class ChickenA {
        @Inject
        public ChickenA(EggB b) {
        }
    }

    public static class EggB {
        @Inject
        public EggB(ChickenA a) {
        }
    }

    static final class Container {
        private final Map<Class<?>, Object> singletons = new HashMap<>();
        private final Deque<Class<?>> creating = new ArrayDeque<>();

        <T> T get(Class<T> type) {
            Object existing = singletons.get(type);
            if (existing != null) {
                return type.cast(existing);
            }
            if (creating.contains(type)) {
                throw new IllegalStateException("circular dependency: " + creating.reversed().stream()
                        .map(Class::getSimpleName).toList() + " -> " + type.getSimpleName());
            }
            creating.push(type);
            try {
                Constructor<?> constructor = Arrays.stream(type.getConstructors())
                        .filter(c -> c.isAnnotationPresent(Inject.class))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("no @Inject constructor on " + type.getSimpleName()));
                Object[] dependencies = Arrays.stream(constructor.getParameterTypes()).map(this::get).toArray();
                T instance = type.cast(constructor.newInstance(dependencies));
                singletons.put(type, instance);
                return instance;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("could not create " + type.getSimpleName(), e);
            } finally {
                creating.pop();
            }
        }
    }

    public static void main(String[] args) {
        Container container = new Container();
        System.out.println("get(OrderService):");
        OrderService service = container.get(OrderService.class);
        System.out.println("same repository instance: " + (service.repository == container.get(OrderRepository.class)));

        try {
            container.get(ChickenA.class);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}
