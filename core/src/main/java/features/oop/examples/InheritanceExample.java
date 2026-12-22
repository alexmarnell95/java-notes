package features.oop.examples;

/**
 * Inheritance: a subclass extends a parent, reuses its code, and overrides what's different.
 * Use it when "Child IS-A Parent" is true.
 *
 * The parent's private fields stay private: the subclass uses the parent's methods instead. That way the
 * parent's own checks still run.
 */
public final class InheritanceExample {

    static class Vehicle {
        private final String name;
        private int kmDriven;                        // private: subclasses must go through drive()

        Vehicle(String name) {
            this.name = name;
        }

        void drive(int km) {
            if (km <= 0) {
                throw new IllegalArgumentException("km must be positive");
            }
            kmDriven += km;
        }

        String describe() {
            return name + " has done " + kmDriven + " km";
        }
    }

    static final class ElectricVan extends Vehicle { // ElectricVan IS-A Vehicle
        private final int range;                     // an extra field
        private int charge;

        ElectricVan(String name, int range) {
            super(name);                             // call the parent constructor first
            this.range = range;
            this.charge = range;
        }

        @Override                                    // compiler checks this really overrides something
        void drive(int km) {
            if (km > charge) {                       // the extra rule...
                throw new IllegalStateException("not enough charge for " + km + " km");
            }
            super.drive(km);                         // ...then the parent's version does the rest
            charge -= km;
        }

        void recharge() {                            // an extra method
            charge = range;
        }

        void driveFullRange() {
            recharge();
            drive(range);                            // inherited and own methods are called the same way
        }
    }

    public static void main(String[] args) {
        ElectricVan van = new ElectricVan("Van", 200);
        van.drive(150);
        try {
            van.drive(100);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());      // not enough charge for 100 km
        }
        van.driveFullRange();
        System.out.println(van.describe());          // Van has done 350 km: inherited from Vehicle
    }
}
