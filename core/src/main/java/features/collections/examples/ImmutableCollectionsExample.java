package features.collections.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immutable collections: List.of, Set.of, Map.of and List.copyOf. Any attempt to modify them throws
 * UnsupportedOperationException. They don't allow nulls.
 */
public final class ImmutableCollectionsExample {

    public static void main(String[] args) {
        List<String> list = List.of("a", "b");
        Set<Integer> set = Set.of(1, 2, 3);
        Map<String, Integer> map = Map.of("one", 1, "two", 2);

        List<String> mutable = new ArrayList<>(list);   // need a changeable copy? wrap it in a new ArrayList
        mutable.add("c");
        List<String> frozen = List.copyOf(mutable);     // immutable snapshot

        System.out.println(list + " " + set.size() + " " + map.get("two") + " " + frozen);
        try {
            frozen.add("d");
        } catch (UnsupportedOperationException e) {
            System.out.println("can't modify an immutable list");
        }
    }
}
