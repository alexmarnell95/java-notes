package mockito.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import support.JvmFlags;
import support.TestRunner;

/**
 * Capture an object the code under test created and passed to a mock, then check its fields.
 */
public final class ArgumentCaptorExample {

    record Event(String type, String detail) {
    }

    interface EventBus {
        void publish(Event event);
    }

    @Test
    void publishesLoginEvent() {
        EventBus bus = mock(EventBus.class);
        bus.publish(new Event("LOGIN", "alice"));        // imagine this happens inside the class under test

        ArgumentCaptor<Event> captor = ArgumentCaptor.forClass(Event.class);
        verify(bus).publish(captor.capture());
        assertEquals("LOGIN", captor.getValue().type());
        assertEquals("alice", captor.getValue().detail());
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.mockitoAgent(), ArgumentCaptorExample.class, args)) {
            return;
        }
        TestRunner.run(ArgumentCaptorExample.class);
    }
}
