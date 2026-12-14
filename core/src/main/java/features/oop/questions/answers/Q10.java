package features.oop.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Q10: Putting it together: payroll.
 *
 * Where each principle appears:
 * - ENCAPSULATION: all fields are private. logHours() checks its input. Payroll.payees() returns a copy,
 *   so its list can't be changed from outside (Q3).
 * - ABSTRACTION: Payroll only knows about Payable (amountDue, summary). It has no idea how salaries,
 *   overtime or invoices are calculated.
 * - INHERITANCE: SalariedEmployee and HourlyEmployee extend Employee, sharing its id, name and payee().
 * - POLYMORPHISM: total() and payslips() call amountDue() on each Payable, and each class's own version
 *   runs.
 * - COMPOSITION: Payroll HAS a list of Payables. It isn't a kind of list (Q9).
 *
 * Remember:
 * - An abstract class can implement an interface without implementing all of its methods. Employee
 *   leaves amountDue() to its subclasses.
 * - Here, interface (Payable) + abstract base class (Employee) + concrete subclasses all work together.
 *   The interface lets unrelated things like Invoice join in, and the base class shares code between
 *   the related employee types.
 */
public final class Q10 {

    abstract static class Employee implements Q8.Payable {
        private final String id;
        private final String name;

        protected Employee(String id, String name) {
            this.id = Objects.requireNonNull(id);
            this.name = Objects.requireNonNull(name);
        }

        @Override
        public String payee() {
            return name + " (" + id + ")";
        }
        // amountDue() isn't implemented here: each kind of employee is paid differently
    }

    static final class SalariedEmployee extends Employee {
        private final long annualSalary; // in pence

        SalariedEmployee(String id, String name, long annualSalary) {
            super(id, name);
            this.annualSalary = annualSalary;
        }

        @Override
        public long amountDue() {
            return annualSalary / 12; // integer division drops any fraction of a penny
        }
    }

    static final class HourlyEmployee extends Employee {
        private static final int OVERTIME_THRESHOLD_HOURS = 160;

        private final long hourlyRate; // in pence
        private int hoursThisMonth;

        HourlyEmployee(String id, String name, long hourlyRate) {
            super(id, name);
            this.hourlyRate = hourlyRate;
        }

        public void logHours(int hours) {
            if (hours <= 0) {
                throw new IllegalArgumentException("hours must be positive, was " + hours);
            }
            hoursThisMonth += hours;
        }

        @Override
        public long amountDue() {
            int regularHours = Math.min(hoursThisMonth, OVERTIME_THRESHOLD_HOURS);
            int overtimeHours = hoursThisMonth - regularHours;
            return regularHours * hourlyRate + overtimeHours * hourlyRate * 3 / 2;
        }
    }

    static final class Payroll {
        private final List<Q8.Payable> payees = new ArrayList<>();

        public void add(Q8.Payable payee) {
            payees.add(Objects.requireNonNull(payee));
        }

        public List<Q8.Payable> payees() {
            return List.copyOf(payees);
        }

        public long total() {
            long total = 0;
            for (Q8.Payable payee : payees) {
                total += payee.amountDue();
            }
            return total;
        }

        public List<String> payslips() {
            List<String> slips = new ArrayList<>();
            for (Q8.Payable payee : payees) {
                slips.add(payee.summary());
            }
            return slips;
        }
    }

    public static void main(String[] args) {
        HourlyEmployee carol = new HourlyEmployee("E002", "Carol", 2_000); // £20/hour
        carol.logHours(150);
        carol.logHours(20); // 170 hours: 10 of them overtime

        Q8.Contractor dave = new Q8.Contractor("Dave", 50_000);
        dave.logDays(2);

        Payroll payroll = new Payroll();
        payroll.add(new SalariedEmployee("E001", "Alice", 4_800_000)); // £48,000/year
        payroll.add(carol);
        payroll.add(dave);
        payroll.add(new Q8.Invoice("Office Supplies Ltd", 12_345));

        for (String payslip : payroll.payslips()) {
            System.out.println(payslip);
        }
        System.out.printf("Total: GBP %,.2f%n", payroll.total() / 100.0);
    }
}
