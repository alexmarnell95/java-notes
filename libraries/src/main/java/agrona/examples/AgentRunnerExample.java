package agrona.examples;

import org.agrona.concurrent.Agent;
import org.agrona.concurrent.AgentRunner;
import org.agrona.concurrent.BackoffIdleStrategy;
import support.JvmFlags;

/**
 * An Agent does a little work per call; the AgentRunner calls it in a loop on its own thread.
 */
public final class AgentRunnerExample {

    static final class CountingAgent implements Agent {
        volatile int count;

        @Override
        public int doWork() {
            if (count < 5) {
                count++;
                return 1;          // did some work: call again straight away
            }
            return 0;              // nothing to do: the idle strategy waits
        }

        @Override
        public String roleName() {
            return "counter";
        }
    }

    public static void main(String[] args) throws InterruptedException {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, AgentRunnerExample.class, args)) {
            return;
        }
        CountingAgent agent = new CountingAgent();
        AgentRunner runner = new AgentRunner(new BackoffIdleStrategy(), Throwable::printStackTrace, null, agent);
        AgentRunner.startOnThread(runner);
        Thread.sleep(100);
        runner.close();                                   // stops the loop and joins the thread
        System.out.println("count = " + agent.count);    // count = 5
    }
}
