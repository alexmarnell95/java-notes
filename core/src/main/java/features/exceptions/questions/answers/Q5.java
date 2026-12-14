package features.exceptions.questions.answers;

/**
 * Q5: Custom exceptions.
 *
 * Remember:
 * - Extend Exception for a CHECKED exception and RuntimeException for an UNCHECKED one.
 * - Make it CHECKED when the caller can reasonably recover and should be made to think about it, e.g.
 *   "insufficient funds: show the user a message".
 * - Make it UNCHECKED when it signals a bug, or when callers can't do anything useful with it. Most
 *   modern frameworks (Spring, for example) prefer unchecked exceptions.
 * - Add fields that carry useful context (the balance and the amount requested), not just a message.
 * - Provide a constructor that takes a cause, so it can wrap other exceptions (Q6).
 * - Before writing your own, check whether a standard one fits: IllegalArgumentException,
 *   IllegalStateException, UnsupportedOperationException.
 */
public final class Q5 {

    static final class InsufficientFundsException extends Exception {
        private static final long serialVersionUID = 1L; // exceptions are Serializable, so give them a version id
        private final long balance;
        private final long requested;

        InsufficientFundsException(long balance, long requested) {
            super("insufficient funds: balance " + balance + ", requested " + requested);
            this.balance = balance;
            this.requested = requested;
        }

        long shortfall() {
            return requested - balance;
        }
    }

    static final class Account {
        private long balance = 5_000;

        void withdraw(long amount) throws InsufficientFundsException {
            if (amount > balance) {
                throw new InsufficientFundsException(balance, amount);
            }
            balance -= amount;
        }
    }

    public static void main(String[] args) {
        Account account = new Account();
        try {
            account.withdraw(8_000);
        } catch (InsufficientFundsException e) {
            System.out.println(e.getMessage());
            System.out.println("You need another " + e.shortfall() + "p");
        }
    }
}
