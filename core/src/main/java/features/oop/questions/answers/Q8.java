package features.oop.questions.answers;

import java.util.List;

/**
 * Q8: Interfaces.
 *
 * Invoice and Contractor have nothing in common except that both get paid, so they share an interface
 * rather than a parent class. totalDue() works with anything Payable.
 *
 * Interface or abstract class?
 * - INTERFACE: a capability ("can be paid", "can be compared") that unrelated classes can share.
 *   A class can implement many interfaces.
 * - ABSTRACT CLASS: a common base for closely related classes that share state (fields) and code.
 *   A class can extend only one class.
 * - Rule of thumb: start with an interface. Add an abstract class (which can implement that interface)
 *   when several implementations need to share fields or code. Q10 does exactly this.
 *
 * Remember:
 * - Interface methods are public and abstract by default. Implementations must declare them public.
 * - Interfaces can have default methods (with a body that implementations inherit or override),
 *   static methods and private helper methods, but no instance fields.
 * - Any "field" in an interface is implicitly public static final, i.e. a constant.
 */
public final class Q8 {

    interface Payable {
        long amountDue(); // in pence

        String payee();

        default String summary() {
            return String.format("%-30s GBP %,10.2f", payee(), amountDue() / 100.0);
        }
    }

    static final class Invoice implements Payable {
        private final String supplier;
        private final long amount;

        Invoice(String supplier, long amount) {
            this.supplier = supplier;
            this.amount = amount;
        }

        @Override
        public long amountDue() {
            return amount;
        }

        @Override
        public String payee() {
            return supplier + " (invoice)";
        }
    }

    static final class Contractor implements Payable {
        private final String name;
        private final long dayRate;
        private int daysWorked;

        Contractor(String name, long dayRate) {
            this.name = name;
            this.dayRate = dayRate;
        }

        public void logDays(int days) {
            if (days <= 0) {
                throw new IllegalArgumentException("days must be positive");
            }
            daysWorked += days;
        }

        @Override
        public long amountDue() {
            return dayRate * daysWorked;
        }

        @Override
        public String payee() {
            return name + " (contractor)";
        }
    }

    static long totalDue(List<Payable> payables) {
        long total = 0;
        for (Payable payable : payables) {
            total += payable.amountDue();
        }
        return total;
    }

    public static void main(String[] args) {
        Contractor dave = new Contractor("Dave", 50_000);
        dave.logDays(3);
        List<Payable> payables = List.of(new Invoice("Office Supplies Ltd", 12_345), dave);

        for (Payable payable : payables) {
            System.out.println(payable.summary());
        }
        System.out.printf("Total: GBP %,.2f%n", totalDue(payables) / 100.0);
    }
}
