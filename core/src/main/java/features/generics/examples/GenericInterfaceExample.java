package features.generics.examples;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * A generic interface: a contract that works for any type. Implementations can stay generic, or choose the
 * types. Passing in a Function is how generic code gets something type-specific (here, an item's key).
 */
public final class GenericInterfaceExample {

    interface Cache<K, V> {
        void store(V value);

        Optional<V> find(K key);        // Optional says "may be missing" in the return type

        List<V> all();
    }

    /** Stays generic. LinkedHashMap keeps the order in which keys were first added. */
    static final class MapCache<K, V> implements Cache<K, V> {
        private final Map<K, V> values = new LinkedHashMap<>();
        private final Function<V, K> keyOf;

        MapCache(Function<V, K> keyOf) {
            this.keyOf = keyOf;
        }

        @Override
        public void store(V value) {
            values.put(keyOf.apply(value), value);         // the same key replaces the old value
        }

        @Override
        public Optional<V> find(K key) {
            return Optional.ofNullable(values.get(key));   // null becomes Optional.empty()
        }

        @Override
        public List<V> all() {
            return new ArrayList<>(values.values());       // a copy: changing it doesn't affect the cache
        }
    }

    /** Chooses the types: no type parameters left. */
    static final class UpperCase implements Function<String, String> {
        @Override
        public String apply(String s) {
            return s.toUpperCase();
        }
    }

    record City(String code, String name) {
    }

    public static void main(String[] args) {
        Cache<String, City> cities = new MapCache<>(City::code);
        cities.store(new City("PAR", "Paris"));
        cities.store(new City("LON", "London"));
        cities.store(new City("PAR", "Paris, France"));    // replaces the first
        System.out.println(cities.find("PAR").map(City::name).orElse("?")); // Paris, France
        System.out.println(cities.find("XXX"));            // Optional.empty
        cities.all().clear();
        System.out.println(cities.all().size());           // 2: only the copy was cleared
        System.out.println(new UpperCase().apply("hi"));   // HI
    }
}
