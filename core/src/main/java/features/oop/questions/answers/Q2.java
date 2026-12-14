package features.oop.questions.answers;

/**
 * Q2: Encapsulation.
 *
 * The balance is private and has no setter. The only way to change it is deposit() or withdraw(), and
 * both check their input first. So the class's rule ("the balance is never negative") can't be broken
 * from outside.
 *
 * Remember:
 * - Encapsulation = private fields + public methods that check the rules before changing the state.
 *   A rule the object always keeps true is called an INVARIANT.
 * - Don't add a getter and setter for every field automatically. A public setBalance() would let anyone
 *   bypass the rules, which defeats the point.
 * - Never use double for money: 0.1 + 0.2 == 0.30000000000000004. Use a long of the smallest unit
 *   (pence), or BigDecimal.
 * - Reject bad input with an exception: IllegalArgumentException for a bad argument,
 *   IllegalStateException when the call is invalid right now (e.g. not enough funds).
 */
public final class Q2 {

    // Not final, because Q4 extends it.
    static class BankAccount {
        private final String owner;
        private long balance; // in pence

        BankAccount(String owner) {
            if (owner == null || owner.isBlank()) {
                throw new IllegalArgumentException("owner is required");
            }
            this.owner = owner;
        }

        public void deposit(long amount) {
            requirePositive(amount);
            balance += amount;
        }

        public void withdraw(long amount) {
            requirePositive(amount);
            if (amount > balance) {
                throw new IllegalStateException("insufficient funds: balance " + balance + ", requested " + amount);
            }
            balance -= amount;
        }

        public long getBalance() {
            return balance;
        }

        public String getOwner() {
            return owner;
        }

        // private: a detail of how this class works, not part of what it offers to others
        private static void requirePositive(long amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("amount must be positive, was " + amount);
            }
        }
    }

    public static void main(String[] args) {
        BankAccount account = new BankAccount("Alice");
        account.deposit(10_000);
        account.withdraw(2_500);
        System.out.println(account.getOwner() + " has " + account.getBalance() + "p"); // 7500p

        try {
            account.withdraw(1_000_000);
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        // account.balance = 1_000_000;  <- doesn't compile outside BankAccount's own code
    }
}
