package features.oop.examples;

/**
 * Encapsulation: private fields, changed only through methods that enforce the rules.
 */
public final class EncapsulationExample {

    static final class Counter {
        private int count; // private: nothing outside can set it to a bad value

        public void increment() {
            count++;
        }

        public void reset() {
            count = 0;
        }

        public int getCount() { // read access, but no setter
            return count;
        }
    }

    public static void main(String[] args) {
        Counter counter = new Counter();
        counter.increment();
        counter.increment();
        System.out.println(counter.getCount()); // 2
        // counter.count = -5;  <- doesn't compile: count is private
    }
}
