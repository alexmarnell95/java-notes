package features.oop.questions.attempts;

import java.util.List;

public class Q8 {
  interface Payable {
    double amountDue();

    String payee();

    default void summary() {
      System.out.println("Amount due: " + amountDue() + ", Payee: " + payee());
    }
  }

  static class Invoice implements Payable {
    String supplier;
    double amount;

    public Invoice(String supplier, double amount) {
      this.supplier = supplier;
      this.amount = amount;
    }

    @Override
    public double amountDue() {
      return amount;
    }

    @Override
    public String payee() {
      return supplier;
    }
  }

  static class Contractor implements Payable {
    String name;
    double rate;
    int daysWorked;

    public Contractor(String name, double rate, int daysWorked) {
      this.name = name;
      this.rate = rate;
      this.daysWorked = daysWorked;
    }

    @Override
    public double amountDue() {
      return rate * daysWorked;
    }

    @Override
    public String payee() {
      return name;
    }
  }

  static double totalDue(List<Payable> payables) {
    double total = 0;
    for (int i = 0; i < payables.size(); i++) {
      total += payables.get(i).amountDue();
    }
    return total;
  }

  static void main() {
    List<Payable> payables = List.of(new Contractor("Bob", 1500, 2), new Invoice("Screwfix", 1200));
    System.out.println(totalDue(payables));
  }
}
