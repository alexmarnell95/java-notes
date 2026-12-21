package features.exceptions.questions.attempts;

public class q5 {
  static class InsufficientFundsException extends Exception {
    private int balance;
    private int amountRequested;

    InsufficientFundsException(int balance, int amountRequested) {
      super("Insufficient funds: Balance: " + balance + " Amount requested: " + amountRequested);
      this.balance = balance;
      this.amountRequested = amountRequested;
    }

  }

  public static void withdraw(int balance, int amount) throws InsufficientFundsException {
    if (balance < amount) {
      throw new InsufficientFundsException(balance, amount);
    }
  }

  static void main() {
    int balance = 100;
    try {
      withdraw(balance, 10);
      withdraw(balance, 101);
    } catch (InsufficientFundsException e) {
      System.err.println(e);
    }
  }
}
