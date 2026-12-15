package mockito.questions.answers;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import support.JvmFlags;
import support.TestRunner;

/**
 * Q3: Verifying interactions.
 *
 *   verify(mock).method(args)              called exactly once with these arguments
 *   verify(mock, times(2)) / never() / atLeastOnce() / atMost(3)
 *   InOrder inOrder = inOrder(a, b); inOrder.verify(a)...; inOrder.verify(b)...   checks the order of calls
 *   verifyNoMoreInteractions(mock)          fails if there were calls you didn't verify
 *
 * GOOD uses: checking SIDE EFFECTS that are the whole point of the code (an email was sent, an audit
 * record was written, payment was NOT taken when stock was missing).
 * BRITTLE uses: verifying every internal call, or verifyNoMoreInteractions everywhere. The test then
 * breaks whenever the implementation is restructured, even though the behaviour is the same. Prefer
 * checking RESULTS. Verify only the interactions that matter.
 *
 * Remember:
 * - Stub queries (methods that return data). Verify commands (methods that cause side effects).
 * - never() is very useful for "this must NOT happen" (no payment, no email on failure).
 */
public final class Q3 {

    interface AuditLog {
        void record(String event);
    }

    interface Mailer {
        void send(String to, String text);
    }

    static final class PasswordReset {
        private final AuditLog audit;
        private final Mailer mailer;

        PasswordReset(AuditLog audit, Mailer mailer) {
            this.audit = audit;
            this.mailer = mailer;
        }

        void reset(String user, boolean knownUser) {
            audit.record("reset requested for " + user);
            if (knownUser) {
                mailer.send(user, "your reset link");
                audit.record("reset email sent to " + user);
            }
        }
    }

    @Test
    void knownUserGetsAnEmail() {
        AuditLog audit = mock(AuditLog.class);
        Mailer mailer = mock(Mailer.class);
        new PasswordReset(audit, mailer).reset("alice", true);

        verify(mailer).send("alice", "your reset link");
        verify(audit, times(2)).record(org.mockito.ArgumentMatchers.anyString());

        InOrder order = inOrder(audit, mailer);
        order.verify(audit).record("reset requested for alice");
        order.verify(mailer).send("alice", "your reset link");
        order.verify(audit).record("reset email sent to alice");
    }

    @Test
    void unknownUserGetsNoEmail() {
        AuditLog audit = mock(AuditLog.class);
        Mailer mailer = mock(Mailer.class);
        new PasswordReset(audit, mailer).reset("mallory", false);

        verify(mailer, never()).send(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
        verify(audit, atLeastOnce()).record("reset requested for mallory");
        verifyNoMoreInteractions(audit);           // only the one audit entry
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.mockitoAgent(), Q3.class, args)) {
            return;
        }
        TestRunner.run(Q3.class);
    }
}
