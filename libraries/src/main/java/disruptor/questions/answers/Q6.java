package disruptor.questions.answers;

import com.lmax.disruptor.ExceptionHandler;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.util.DaemonThreadFactory;

/**
 * Q6: Exceptions in handlers.
 *
 * By default (FatalExceptionHandler) an exception from onEvent is logged and rethrown, which STOPS that
 * handler's thread for good. The producer doesn't know. It keeps publishing until the ring buffer is
 * FULL, because the stopped handler never frees a slot. Then next() / publishEvent() block FOREVER: the
 * whole system hangs, with only one log line to show why. (The demo uses tryPublishEvent, which returns
 * false instead of blocking, so it can show the ring filling up.)
 *
 * Usually you want a handler that logs the bad event (with its sequence, so it can be investigated)
 * and CONTINUES with the next one: disruptor.setDefaultExceptionHandler(...), or
 * handleExceptionsFor(handler).with(...) for one handler. Better still, catch the exceptions you expect
 * inside onEvent, so the event handler decides what to do with bad input.
 *
 * Remember:
 * - Default = the handler thread dies, the ring fills, and producers block forever.
 * - Always set an exception handler that logs and continues (or one that deliberately shuts down cleanly).
 * - Use tryPublishEvent / tryNext when a producer must never block.
 */
public final class Q6 {

    static final class TextEvent {
        String text;
    }

    static int parse(TextEvent event) {
        return Integer.parseInt(event.text);           // throws for "oops"
    }

    static Disruptor<TextEvent> create(int[] handled) {
        Disruptor<TextEvent> disruptor = new Disruptor<>(TextEvent::new, 8, DaemonThreadFactory.INSTANCE);
        disruptor.handleEventsWith((event, sequence, endOfBatch) -> {
            parse(event);
            handled[0]++;
        });
        return disruptor;
    }

    static int publishUntilFull(RingBuffer<TextEvent> ring, int attempts) throws InterruptedException {
        int published = 0;
        for (int i = 0; i < attempts; i++) {
            String text = i == 2 ? "oops" : String.valueOf(i);
            if (!ring.tryPublishEvent((event, sequence) -> event.text = text)) {
                break;                                 // full: publishEvent would block here forever
            }
            published++;
            Thread.sleep(1);
        }
        return published;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("default exception handler:");
        int[] handled = new int[1];
        Disruptor<TextEvent> broken = create(handled);
        RingBuffer<TextEvent> ring = broken.start();
        int published = publishUntilFull(ring, 50);
        System.out.printf("  published %d of 50 before the 8-slot ring was full; handled %d%n", published, handled[0]);
        broken.halt();
        // published 10 of 50 before the 8-slot ring was full; handled 2
        // (the default handler's SEVERE log and stack trace go to stderr, so they may appear further down)

        System.out.println("log-and-continue exception handler:");
        int[] handled2 = new int[1];
        Disruptor<TextEvent> robust = create(handled2);
        robust.setDefaultExceptionHandler(new ExceptionHandler<>() {
            @Override
            public void handleEventException(Throwable e, long sequence, TextEvent event) {
                System.out.println("  skipped bad event at sequence " + sequence + " (\"" + event.text + "\"): " + e);
            }

            @Override
            public void handleOnStartException(Throwable e) {
                e.printStackTrace();
            }

            @Override
            public void handleOnShutdownException(Throwable e) {
                e.printStackTrace();
            }
        });
        RingBuffer<TextEvent> ring2 = robust.start();
        published = publishUntilFull(ring2, 50);
        robust.shutdown();
        System.out.printf("  published %d of 50; handled %d (all but the bad one)%n", published, handled2[0]);
        // skipped bad event at sequence 2 ("oops"): java.lang.NumberFormatException: For input string: "oops"
        // published 50 of 50; handled 49 (all but the bad one)
    }
}
