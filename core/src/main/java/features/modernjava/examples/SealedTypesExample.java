package features.modernjava.examples;

/**
 * Sealed interface + records + exhaustive switch: the compiler knows every case, so no default is needed.
 *
 * sealed ... permits lists the ONLY types allowed to implement it. Each one must say what happens next:
 *   final       can't be extended (records are always final)
 *   sealed      can be extended, but only by its own permits list
 *   non-sealed  open again: anyone can extend it
 *
 * Any other class that tries: "class is not allowed to extend sealed class: Payment (as it is not listed in
 * its 'permits' clause)".
 */
public final class SealedTypesExample {

    sealed interface Payment permits Cash, Card, Other {
    }

    record Cash(int pence) implements Payment {
    }

    record Card(int pence, String lastDigits) implements Payment {
    }

    static non-sealed class Other implements Payment {
    }

    static final class Voucher extends Other {            // allowed: Other is non-sealed
    }

    static String receipt(Payment payment) {
        return switch (payment) {                         // exhaustive: no default
            case Cash c -> "cash " + c.pence();
            case Card c when c.pence() == 0 -> "card check";
            case Card c -> "card ending " + c.lastDigits();
            case Other o -> o.getClass().getSimpleName();
        };
        // Permit a new type and forget it here: "the switch expression does not cover all possible input
        // values". Adding a default would hide that mistake.
    }

    public static void main(String[] args) {
        System.out.println(receipt(new Cash(250)));            // cash 250
        System.out.println(receipt(new Card(0, "1234")));      // card check
        System.out.println(receipt(new Card(999, "1234")));    // card ending 1234
        System.out.println(receipt(new Voucher()));            // Voucher
    }
}
