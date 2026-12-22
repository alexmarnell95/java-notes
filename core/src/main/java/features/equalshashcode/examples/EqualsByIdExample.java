package features.equalshashcode.examples;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

/**
 * Equality by id: two objects are "the same thing" if their id matches, even if other fields differ.
 * That's why this is a class: a record's equals() compares every component.
 *
 * compareTo() should agree with equals(): return 0 exactly when equals() is true. TreeSet and TreeMap only
 * use compareTo(), so if they disagree, a TreeSet and a HashSet would hold different elements.
 */
public final class EqualsByIdExample {

    static final class Device implements Comparable<Device> {
        private final String serial;
        private final String label;

        Device(String serial, String label) {
            this.serial = Objects.requireNonNull(serial, "serial");   // NullPointerException naming the field
            this.label = Objects.requireNonNull(label, "label");
        }

        String label() {
            return label;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Device other && serial.equals(other.serial); // the id only
        }

        @Override
        public int hashCode() {
            return serial.hashCode();                                 // the same field as equals()
        }

        @Override
        public int compareTo(Device other) {
            return serial.compareTo(other.serial);                    // 0 exactly when equal
        }

        @Override
        public String toString() {
            return label + " [" + serial + "]";
        }
    }

    public static void main(String[] args) {
        List<Device> scans = List.of(
                new Device("S2", "Laptop"), new Device("S1", "Phone"), new Device("S2", "laptop (old label)"));

        Map<Device, Integer> counts = new HashMap<>();
        for (Device device : scans) {
            counts.merge(device, 1, Integer::sum);                    // the two S2s count as one key
        }
        System.out.println(counts.size() + " devices, S2 seen " + counts.get(new Device("S2", "?"))); // 2 devices, S2 seen 2

        System.out.println(new TreeSet<>(scans));                     // [Phone [S1], Laptop [S2]]: natural order
        List<Device> byLabel = new ArrayList<>(counts.keySet());
        byLabel.sort(Comparator.comparing(Device::label));            // another order, from outside the class
        System.out.println(byLabel);                                  // [Laptop [S2], Phone [S1]]
    }
}
