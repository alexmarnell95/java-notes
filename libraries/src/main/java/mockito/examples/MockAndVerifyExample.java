package mockito.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import support.JvmFlags;
import support.TestRunner;

/**
 * mock -> when/thenReturn -> act -> assert -> verify.
 */
public final class MockAndVerifyExample {

    interface Repository {
        String findName(int id);

        void delete(int id);
    }

    record Greeter(Repository repo) {
        String greet(int id) {
            return "Hello, " + repo.findName(id);
        }
    }

    @Test
    void greetsByName() {
        Repository repo = mock(Repository.class);
        when(repo.findName(1)).thenReturn("Alice");       // stub

        assertEquals("Hello, Alice", new Greeter(repo).greet(1));

        verify(repo).findName(1);                         // it was called once
        verify(repo, never()).delete(1);                  // and this wasn't
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.mockitoAgent(), MockAndVerifyExample.class, args)) {
            return;
        }
        TestRunner.run(MockAndVerifyExample.class);
    }
}
