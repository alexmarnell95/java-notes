package mockito.questions.answers;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.exceptions.misusing.InvalidUseOfMatchersException;
import support.JvmFlags;
import support.TestRunner;

/**
 * Q4: Argument matchers and ArgumentCaptor.
 *
 * Matchers loosen what counts as a match: any(), any(Type.class), anyString(), anyInt(), eq(value),
 * argThat(x -> condition), isNull(), startsWith("...")...
 *
 * THE RULE: if ANY argument uses a matcher, ALL arguments must. Wrap plain values in eq():
 *   when(repo.find("alice", anyInt()))       -> InvalidUseOfMatchersException
 *   when(repo.find(eq("alice"), anyInt()))   -> fine
 *
 * ArgumentCaptor: when the code under test CREATES an object and passes it to a dependency, you can't
 * stub or verify with an object you built yourself. Capture the real argument instead, then assert on
 * its fields.
 *
 * Remember:
 * - All matchers or no matchers. Use eq() for the fixed values.
 * - ArgumentCaptor.forClass(Type.class) + verify(mock).method(captor.capture()) + captor.getValue()
 *   (or getAllValues() for several calls).
 * - Prefer exact values when you know them. They make tests stricter and failures clearer.
 */
public final class Q4 {

    record Email(String to, String subject, String body) {
    }

    interface EmailSender {
        void send(Email email);
    }

    interface UserRepository {
        String find(String name, int version);
    }

    static final class WelcomeService {
        private final EmailSender sender;

        WelcomeService(EmailSender sender) {
            this.sender = sender;
        }

        void welcome(String name, String address) {
            sender.send(new Email(address, "Welcome, " + name + "!", "Thanks for joining, " + name + "."));
        }
    }

    @Test
    void matchers() {
        UserRepository repo = mock(UserRepository.class);
        when(repo.find(eq("alice"), anyInt())).thenReturn("Alice (any version)");
        when(repo.find(argThat(name -> name.startsWith("b")), eq(2))).thenReturn("a b-user at version 2");

        assertEquals("Alice (any version)", repo.find("alice", 7));
        assertEquals("a b-user at version 2", repo.find("bob", 2));
        verify(repo).find(eq("alice"), anyInt());
    }

    @Test
    void mixingMatchersAndValuesFails() {
        UserRepository repo = mock(UserRepository.class);
        assertThrows(InvalidUseOfMatchersException.class, () -> when(repo.find("alice", anyInt())).thenReturn("x"));
    }

    @Test
    void captureTheEmail() {
        EmailSender sender = mock(EmailSender.class);
        new WelcomeService(sender).welcome("Alex", "alex@example.com");

        ArgumentCaptor<Email> captor = ArgumentCaptor.forClass(Email.class);
        verify(sender).send(captor.capture());
        Email sent = captor.getValue();
        assertAll(
                () -> assertEquals("alex@example.com", sent.to()),
                () -> assertEquals("Welcome, Alex!", sent.subject()),
                () -> assertTrue(sent.body().contains("Alex")));
        verify(sender).send(any(Email.class));
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.mockitoAgent(), Q4.class, args)) {
            return;
        }
        TestRunner.run(Q4.class);
    }
}
