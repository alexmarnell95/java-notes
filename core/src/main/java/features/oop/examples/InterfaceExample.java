package features.oop.examples;

import java.util.List;

/**
 * Interface: a contract that says what a class can do. A class can implement several interfaces.
 * Interfaces can have default methods (with a body) but no instance fields.
 *
 * Interface or abstract class?
 * - Interface: an ability that unrelated classes can share (CAN-DO). Use it by default.
 * - Abstract class: closely related classes (IS-A) that share fields and code. A class can only extend one.
 */
public final class InterfaceExample {

    interface Rentable {
        String title();                            // abstract: implementers must provide it

        double pricePerDay();

        default String quote(int days) {           // default: inherited, and can be overridden
            return String.format("%-10s x%d = %7.2f", title(), days, pricePerDay() * days);
            // %-10s: text padded to 10, left-aligned. %7.2f: number padded to 7, with 2 decimals
        }
    }

    interface Insurable {
        double insuredValue();
    }

    static final class Car implements Rentable, Insurable { // implements two interfaces
        @Override
        public String title() {                    // interface methods are public
            return "Car";
        }

        @Override
        public double pricePerDay() {
            return 40;
        }

        @Override
        public double insuredValue() {
            return 15_000;
        }
    }

    static final class PartyTent implements Rentable { // nothing in common with Car except being rentable
        private boolean heated;

        void addHeater() {                         // its own method, not part of the interface
            heated = true;
        }

        @Override
        public String title() {
            return "Tent";
        }

        @Override
        public double pricePerDay() {
            return heated ? 75 : 60;
        }
    }

    static double totalPerDay(List<Rentable> items) {
        double total = 0;
        for (Rentable item : items) {
            total += item.pricePerDay();
        }
        return total;
    }

    public static void main(String[] args) {
        Car car = new Car();
        PartyTent tent = new PartyTent();
        tent.addHeater();
        List<Rentable> items = List.of(car, tent);
        for (Rentable item : items) {
            System.out.println(item.quote(2));
        }
        // Car        x2 =   80.00
        // Tent       x2 =  150.00
        System.out.println(totalPerDay(items));    // 115.0
        Insurable insurable = car;                 // the same car, seen as something else
        System.out.println(insurable.insuredValue()); // 15000.0
    }
}
