package features.oop.questions.attempts;

import javax.naming.ServiceUnavailableException;
import java.lang.classfile.Superclass;

public class Q4 {
  static class SavingsAccount extends Q2.BankAccount {
    private float interestRate = 1.05f;
    private long minimumBalance = 500L;

    public SavingsAccount(String name, long amount) {
      super(name, amount);
    }

    public void applyInterest() {
      balance = (long) (balance * interestRate);
    }

    public boolean withdraw(long amount) {
      if (amount > balance || balance - amount < minimumBalance) {
        System.out.println("Can't withdraw " + amount + " as it would leave less than " + minimumBalance);
        return false;
      }
      balance -= amount;
      return true;
    }
  }

  static void main() {
    SavingsAccount account = new SavingsAccount("Alex", 1000);

    account.applyInterest();
    System.out.println("Current balance: " + account.getBalance());

    account.withdraw(600);

  }
}
