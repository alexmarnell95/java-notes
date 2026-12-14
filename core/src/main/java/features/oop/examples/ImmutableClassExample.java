package features.oop.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * Immutable class: its state can't change after construction. Immutable objects are safe to share
 * between threads and to use as map keys.
 *
 * Recipe: final class, private final fields, no setters, defensive copies of mutable inputs and
 * outputs, and "withX" methods that return a NEW object.
 * (For simple data, a record does most of this for you: see equalshashcode/examples/RecordExample.)
 */
public final class ImmutableClassExample {

    static final class Order {                     // final: no subclass can add mutable state
        private final String id;
        private final List<String> items;

        Order(String id, List<String> items) {
            this.id = id;
            this.items = List.copyOf(items);       // copy in: the caller's list can't affect us
        }

        String id() {
            return id;
        }

        List<String> items() {
            return items;                          // already unmodifiable, so safe to return
        }

        Order withItem(String item) {              // "changing" returns a new object
            List<String> newItems = new ArrayList<>(items);
            newItems.add(item);
            return new Order(id, newItems);
        }
    }

    public static void main(String[] args) {
        Order order = new Order("A1", List.of("book"));
        Order bigger = order.withItem("pen");
        System.out.println(order.items());  // [book]: the original is unchanged
        System.out.println(bigger.items()); // [book, pen]
    }
}
