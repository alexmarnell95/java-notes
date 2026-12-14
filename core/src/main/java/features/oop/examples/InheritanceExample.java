package features.oop.examples;

/**
 * Inheritance: a subclass extends a parent, reuses its code, and overrides what's different.
 * Use it when "Child IS-A Parent" is true.
 */
public final class InheritanceExample {

    static class Vehicle {
        private final String name;

        Vehicle(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }

        String describe() {
            return name + " moves";
        }
    }

    static class Bicycle extends Vehicle {           // Bicycle IS-A Vehicle
        private final int gears;

        Bicycle(String name, int gears) {
            super(name);                             // call the parent constructor first
            this.gears = gears;
        }

        @Override                                    // compiler checks this really overrides something
        String describe() {
            return super.describe() + " on two wheels with " + gears + " gears"; // reuse the parent's version
        }
    }

    public static void main(String[] args) {
        Bicycle bike = new Bicycle("Road bike", 21);
        System.out.println(bike.getName());  // inherited from Vehicle
        System.out.println(bike.describe()); // Road bike moves on two wheels with 21 gears
    }
}
