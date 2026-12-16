package features.oop.questions.attempts;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Q10 {


  abstract static class Employee implements Q8.Payable {
    final private String id;
    final private String name;

    Employee(String id, String name) {
      this.id = id;
      this.name = name;
    }

    public String getId() {
      return id;
    }

    public String getName() {
      return name;
    }
  }

  static class SalariedEmployee extends Employee {
    private long salary;
    private double monthlyPay;

    SalariedEmployee(String id, String name, long salary) {
      super(id, name);
      this.salary = salary;
      monthlyPay = salary / 12.0;
    }

    public void setSalary(long salary) {
      this.salary = salary;
      monthlyPay = salary / 12.0;
    }

    public long getSalary() {
      return salary;
    }

    public double getMonthlyPay() {
      return monthlyPay;
    }

    @Override
    public double amountDue() {
      return monthlyPay;
    }

    @Override
    public String payee() {
      return getName();
    }
  }

  static class HourlyEmployee extends Employee {
    private final double hourlyRate;
    private int hoursWorked;
    private int OVERTIME_THRESHOLD = 160;

    HourlyEmployee(String id, String name, double hourlyRate) {
      super(id, name);
      this.hourlyRate = hourlyRate;
    }

    public void logHours(int hours) {
      hoursWorked += hours;
    }


    @Override
    public double amountDue() {
      int regularHours = Math.min(hoursWorked, OVERTIME_THRESHOLD);
      int overtimeHours = hoursWorked - regularHours;
      return regularHours * hourlyRate + overtimeHours * 1.5 * hourlyRate;
    }

    @Override
    public String payee() {
      return getName();
    }
  }


  static class Payroll {
    private final Set<Q8.Payable> payees = new HashSet<>();
    private final List<Q8.Payable> payeeList = new ArrayList<>();

    Payroll() {}

    public void add(Q8.Payable payee) {
      if (payees.add(payee)) {
        payeeList.add(payee);
        System.out.println("Successfully added new payee");
      } else {
        System.out.println("Payee already exists");
      }
    }

    public double total() {
      double total = 0.0;
      for (int i = 0; i < payeeList.size(); i++) {
        total += payeeList.get(i).amountDue();
      }

      return total;
    }

    public List<String> payslips() {
      List<String> slips = new ArrayList<>();
      for (int i = 0; i < payeeList.size(); i++) {
        slips.add(payeeList.get(i).summary());
      }

      return slips;
    }
  }


  static void main() {
    Q10.HourlyEmployee carol = new Q10.HourlyEmployee("E002", "Carol", 2_000); // £20/hour
    carol.logHours(150);
    carol.logHours(20); // 170 hours: 10 of them overtime

    Q8.Contractor dave = new Q8.Contractor("Dave", 50_000, 2);

    Q10.Payroll payroll = new Q10.Payroll();
    payroll.add(new Q10.SalariedEmployee("E001", "Alice", 4_800_000)); // £48,000/year
    payroll.add(carol);
    payroll.add(dave);
    payroll.add(new Q8.Invoice("Office Supplies Ltd", 12_345));

    for (String payslip : payroll.payslips()) {
      System.out.println(payslip);
    }
    System.out.printf("Total: GBP %,.2f%n", payroll.total() / 100.0);
  }

}
