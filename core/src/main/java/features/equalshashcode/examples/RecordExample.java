package features.equalshashcode.examples;

import java.util.HashSet;
import java.util.Set;

/**
 * Records: immutable data classes. equals(), hashCode(), toString(), the constructor and the accessors are
 * all generated from the components.
 *
 * They make good HashMap keys: equals() and hashCode() always agree, and the fields can't be reassigned, so
 * the hash code stays the same (as long as the components are immutable too).
 */
public final class RecordExample {

    record Money(String currency, long amount) {
        Money {                                    // compact constructor: validation only
            if (amount < 0) {
                throw new IllegalArgumentException("amount must not be negative");
            }
        }

        Money plus(Money other) {                  // records can have normal methods too
            return new Money(currency, amount + other.amount);
        }
    }

    public static void main(String[] args) {
        Money a = new Money("GBP", 500);
        Money b = new Money("GBP", 500);
        System.out.println(a);                     // Money[currency=GBP, amount=500]
        System.out.println(a.equals(b));           // true: compares all components
        System.out.println(a.amount());            // 500: the accessor is amount(), not getAmount()
        System.out.println(a.plus(b));             // Money[currency=GBP, amount=1000]

        Set<Money> set = new HashSet<>();
        set.add(a);
        set.add(b);
        System.out.println(set.size());            // 1: equal, so the second isn't added
    }
}
