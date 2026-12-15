package features.oop.questions.attempts;

public class Q2 {
  static class BankAccount {
    String name;
    long balance;

    public BankAccount(String name, long balance) {
      this.name = name;
      this.balance = balance;
    }

    public boolean deposit(long amount) {
      if (amount <= 0) {
        return false;
      }

      balance += amount;
      return true;
    }

    public boolean withdraw(long amount) {
      if (amount <= 0 || amount > balance) {
        System.out.println("Cannot withdraw " + amount + ". Insufficient funds");
        return false;
      }
      balance -= amount;
      return true;
    }

    public long getBalance(){
      return balance;
    }
  }

  static void main() {
    BankAccount account = new BankAccount("Alex", 10_000L);

    System.out.println("Current balance: " + account.getBalance());

    account.deposit(5000L);
    System.out.println("Current balance: " + account.getBalance());

    account.withdraw(1000L);
    System.out.println("Current balance: " + account.getBalance());

    account.withdraw(15_000L);
    System.out.println("Current balance: " + account.getBalance());

  }
}
