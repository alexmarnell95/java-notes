package features.oop.examples;

/**
 * Encapsulation: private fields, changed only through methods that enforce the rules, so the object can
 * never be in an invalid state.
 *
 * Which exception? IllegalArgumentException: the ARGUMENT is wrong, whatever the object's state.
 * IllegalStateException: the argument is fine, but the object can't do that right now.
 */
public final class EncapsulationExample {

    static final class WaterTank {
        private final int capacity;
        private int litres;                     // private: nothing outside can set it to a bad value

        WaterTank(int capacity) {
            requireMoreThanZero(capacity);      // the constructor checks too
            this.capacity = capacity;
        }

        public void fill(int amount) {
            requireMoreThanZero(amount);
            if (litres + amount > capacity) {
                throw new IllegalStateException("only room for " + (capacity - litres));
            }
            litres += amount;                   // change the state only after every check has passed
        }

        public int getLitres() {                // read access, but no setter
            return litres;
        }

        private static void requireMoreThanZero(int amount) { // a shared rule, written once
            if (amount <= 0) {
                throw new IllegalArgumentException("must be more than 0: " + amount);
            }
        }
    }

    public static void main(String[] args) {
        WaterTank tank = new WaterTank(100);
        tank.fill(80);
        System.out.println(tank.getLitres());   // 80
        // tank.litres = -5;                    <- doesn't compile from another file: litres is private
        for (int amount : new int[] {-1, 50}) {
            try {
                tank.fill(amount);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(e);
            }
        }
        // java.lang.IllegalArgumentException: must be more than 0: -1
        // java.lang.IllegalStateException: only room for 20
        System.out.println(tank.getLitres());   // 80: unchanged by the failed calls
    }
}
