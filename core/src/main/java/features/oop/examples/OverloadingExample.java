package features.oop.examples;

/**
 * Overloading: same method name, different parameters, chosen at COMPILE time from the DECLARED types.
 * Overriding: a subclass replaces a parent's method (same name and parameters), chosen at RUN time from the
 * ACTUAL object.
 */
public final class OverloadingExample {

    static class Parcel {
        String label() {
            return "parcel";
        }
    }

    static final class FragileParcel extends Parcel {
        @Override
        String label() {                     // overriding
            return "fragile parcel";
        }
    }

    static int add(int a, int b) {           // overloading: different numbers and types of parameters
        return a + b;
    }

    static double add(double a, double b) {
        return a + b;
    }

    static int add(int a, int b, int c) {
        return a + b + c;
    }

    static String ship(Parcel parcel) {
        return "ship(Parcel) got a " + parcel.label();
    }

    static String ship(FragileParcel parcel) {
        return "ship(FragileParcel) got a " + parcel.label();
    }

    public static void main(String[] args) {
        System.out.println(add(1, 2));       // 3: add(int, int)
        System.out.println(add(1.5, 2.5));   // 4.0: add(double, double)
        System.out.println(add(1, 2, 3));    // 6: add(int, int, int)

        FragileParcel fragile = new FragileParcel();
        Parcel sameObject = fragile;         // the same object, but declared as Parcel
        System.out.println(ship(fragile));     // ship(FragileParcel) got a fragile parcel
        System.out.println(ship(sameObject));  // ship(Parcel) got a fragile parcel
        // The overload followed the variable's type. The overridden label() followed the object.
    }
}
