package tests.core.base.thread;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.exception.WaitException;
import space.sunqian.fj.base.thread.ThreadGate;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class ThreadGateTest {

    @Test
    public void testState() {
        {
            // the initial state is closed
            ThreadGate gate = ThreadGate.of();
            assertFalse(gate.isOpened());
            assertTrue(gate.isClosed());
        }
        {
            // opening and closing change the reported state
            ThreadGate gate = ThreadGate.of();
            gate.open();
            assertTrue(gate.isOpened());
            assertFalse(gate.isClosed());
            gate.close();
            assertFalse(gate.isOpened());
            assertTrue(gate.isClosed());
        }
    }

    @Test
    public void testAwait() throws Exception {
        {
            // opening releases all waiting threads
            ThreadGate gate = ThreadGate.of();
            int threadNum = 10;
            CountDownLatch started = new CountDownLatch(threadNum);
            CountDownLatch done = new CountDownLatch(threadNum);
            AtomicInteger count = new AtomicInteger();

            for (int i = 0; i < threadNum; i++) {
                new Thread(() -> {
                    started.countDown();
                    gate.await();
                    count.incrementAndGet();
                    done.countDown();
                }).start();
            }

            started.await();
            assertEquals(0, count.get());

            gate.open();
            done.await();
            assertEquals(threadNum, count.get());
        }
        {
            // a timeout returns false while closed and true while opened
            ThreadGate gate = ThreadGate.of();
            assertFalse(gate.await(1));
            assertFalse(gate.await(Duration.ofMillis(1)));

            gate.open();
            assertTrue(gate.await(1));
            assertTrue(gate.await(Duration.ofMillis(1)));

            gate.close();
            assertFalse(gate.await(1));
            assertFalse(gate.await(Duration.ofMillis(1)));
        }
        {
            // interruption rethrows WaitException and preserves the interrupt flag
            assertInterrupted(gate -> gate.await());
            assertInterrupted(gate -> gate.await(1_000));
            assertInterrupted(gate -> gate.await(Duration.ofSeconds(1)));
        }
    }

    @Test
    public void testAwaitDurationOverflow() {
        ThreadGate gate = ThreadGate.of();
        assertThrows(ArithmeticException.class, () -> gate.await(Duration.ofSeconds(Long.MAX_VALUE)));
    }

    private static void assertInterrupted(InterruptibleAwait await) {
        ThreadGate gate = ThreadGate.of();
        Thread.currentThread().interrupt();
        try {
            await.await(gate);
            fail("expected WaitException");
        } catch (WaitException e) {
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @FunctionalInterface
    private interface InterruptibleAwait {

        void await(ThreadGate gate);
    }
}
