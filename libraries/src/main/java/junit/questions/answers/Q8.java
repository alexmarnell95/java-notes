package junit.questions.answers;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import support.TestRunner;

/**
 * Q8: Putting it together: testing a bank account.
 *
 * Organised by operation (@Nested), each with:
 * - the HAPPY PATH: the normal case works
 * - BOUNDARIES: exactly the balance, the smallest amount
 * - INVALID INPUT: zero or negative amounts (parameterized), unknown accounts
 * - ERROR CASES: insufficient funds, and the state is UNCHANGED after a failure
 *
 * Always test: the happy path, the boundaries, invalid input, and that a failed operation leaves
 * NOTHING half done (here, a failed transfer must not take money out of the first account).
 *
 * Remember:
 * - One behaviour per test, with a name that says what it checks.
 * - After an exception, assert the state didn't change. Partial updates are real bugs.
 * - Money as long pence (OOP Q2), never double.
 */
@DisplayName("BankAccount")
public final class Q8 {

    static final class InsufficientFundsException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        InsufficientFundsException(String message) {
            super(message);
        }
    }

    static final class BankAccount {
        private long balance;

        BankAccount(long openingBalance) {
            balance = openingBalance;
        }

        void deposit(long pence) {
            requirePositive(pence);
            balance += pence;
        }

        void withdraw(long pence) {
            requirePositive(pence);
            if (pence > balance) {
                throw new InsufficientFundsException("balance " + balance + " is less than " + pence);
            }
            balance -= pence;
        }

        void transferTo(BankAccount other, long pence) {
            withdraw(pence);           // throws before anything changes if it can't be done
            other.deposit(pence);
        }

        long balance() {
            return balance;
        }

        private static void requirePositive(long pence) {
            if (pence <= 0) {
                throw new IllegalArgumentException("amount must be positive: " + pence);
            }
        }
    }

    private BankAccount account;

    @BeforeEach
    void openAccount() {
        account = new BankAccount(1_000);
    }

    @Nested
    @DisplayName("deposit")
    final class Deposit {
        @Test
        @DisplayName("adds to the balance")
        void addsToBalance() {
            account.deposit(500);
            assertEquals(1_500, account.balance());
        }

        @ParameterizedTest(name = "rejects {0}")
        @ValueSource(longs = {0, -1, -500})
        void rejectsNonPositive(long amount) {
            assertThrows(IllegalArgumentException.class, () -> account.deposit(amount));
            assertEquals(1_000, account.balance());
        }
    }

    @Nested
    @DisplayName("withdraw")
    final class Withdraw {
        @Test
        @DisplayName("can take exactly the whole balance")
        void wholeBalance() {
            account.withdraw(1_000);
            assertEquals(0, account.balance());
        }

        @Test
        @DisplayName("fails when funds are insufficient, leaving the balance unchanged")
        void insufficientFunds() {
            InsufficientFundsException e = assertThrows(InsufficientFundsException.class, () -> account.withdraw(1_001));
            assertAll(
                    () -> assertEquals("balance 1000 is less than 1001", e.getMessage()),
                    () -> assertEquals(1_000, account.balance()));
        }
    }

    @Nested
    @DisplayName("transfer")
    final class Transfer {
        private BankAccount other;

        @BeforeEach
        void openOther() {
            other = new BankAccount(0);
        }

        @Test
        @DisplayName("moves money between accounts")
        void movesMoney() {
            account.transferTo(other, 300);
            assertAll(
                    () -> assertEquals(700, account.balance()),
                    () -> assertEquals(300, other.balance()));
        }

        @Test
        @DisplayName("changes neither account when it fails")
        void failedTransferChangesNothing() {
            assertThrows(InsufficientFundsException.class, () -> account.transferTo(other, 5_000));
            assertAll(
                    () -> assertEquals(1_000, account.balance()),
                    () -> assertEquals(0, other.balance()));
        }
    }

    public static void main(String[] args) {
        TestRunner.run(Q8.class);
    }
}
