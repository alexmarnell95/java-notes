package features.oop.questions.answers;

/**
 * Q4: Inheritance.
 *
 * SavingsAccount IS-A BankAccount, so extends fits. It can't touch the private balance, so it works
 * through the parent's public methods. super.withdraw() reuses all of the parent's checks.
 *
 * Remember:
 * - A subclass inherits public, protected and (same-package) package-private members. It can't see
 *   private ones, which keeps the parent's rules enforced even in subclasses.
 * - Every constructor calls a parent constructor first. Write super(...) yourself, or the compiler adds
 *   super() with no arguments, which won't compile if the parent has no no-argument constructor.
 *   (From Java 25 you may put statements before super(...), as long as they don't use `this`.)
 * - super.method() calls the parent's version from inside an override. Use it to ADD behaviour rather
 *   than copying the parent's code.
 * - Put @Override on every overriding method. The compiler then errors if you didn't actually override
 *   anything, e.g. because of a typo in the name or different parameter types.
 * - protected = visible to subclasses and the same package. Use it sparingly: anything protected becomes
 *   something subclasses rely on, so it's hard to change later.
 */
public final class Q4 {

    static final class SavingsAccount extends Q2.BankAccount {
        private final double annualInterestRate; // 0.05 means 5%
        private final long minimumBalance;       // in pence

        SavingsAccount(String owner, double annualInterestRate, long minimumBalance) {
            super(owner); // build the BankAccount part first
            if (annualInterestRate < 0 || minimumBalance < 0) {
                throw new IllegalArgumentException("rate and minimum balance must not be negative");
            }
            this.annualInterestRate = annualInterestRate;
            this.minimumBalance = minimumBalance;
        }

        @Override
        public void withdraw(long amount) {
            if (getBalance() - amount < minimumBalance) {
                throw new IllegalStateException("would go below the minimum balance of " + minimumBalance);
            }
            super.withdraw(amount); // the parent still checks amount > 0 and updates its private balance
        }

        public void applyInterest() {
            long interest = Math.round(getBalance() * annualInterestRate);
            if (interest > 0) { // deposit() rejects 0, so skip it when the interest rounds down to nothing
                deposit(interest);
            }
        }
    }

    public static void main(String[] args) {
        SavingsAccount savings = new SavingsAccount("Bob", 0.05, 1_000);
        savings.deposit(10_000);
        savings.applyInterest();
        System.out.println("After interest: " + savings.getBalance() + "p"); // 10500p

        try {
            savings.withdraw(10_000);
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }

        Q2.BankAccount account = savings; // a SavingsAccount can be used anywhere a BankAccount is expected
        account.withdraw(500);            // ...and its own withdraw() still runs (polymorphism, see Q6)
        System.out.println("Balance: " + account.getBalance() + "p");
    }
}
