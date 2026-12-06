package tests.core.base.thread;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.exception.AwaitingException;
import space.sunqian.fj.base.thread.ThreadGate;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class ThreadGateTest {

    @Test
    public void testInitialState() {
        ThreadGate gate = ThreadGate.of();
        assertFalse(gate.isOpened());
        assertTrue(gate.isClosed());
    }

    @Test
    public void testOpenAndClose() {
        ThreadGate gate = ThreadGate.of();
        gate.open();
        assertTrue(gate.isOpened());
        assertFalse(gate.isClosed());
        gate.close();
        assertFalse(gate.isOpened());
        assertTrue(gate.isClosed());
    }

    @Test
    public void testAwaitBlocksUntilOpened() throws Exception {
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

    @Test
    public void testAwaitTimeout() {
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

    @Test
    public void testAwaitInterrupted() {
        assertInterrupted(gate -> gate.await());
        assertInterrupted(gate -> gate.await(1_000));
        assertInterrupted(gate -> gate.await(Duration.ofSeconds(1)));
    }

    private static void assertInterrupted(InterruptibleAwait await) {
        ThreadGate gate = ThreadGate.of();
        Thread.currentThread().interrupt();
        try {
            await.await(gate);
            fail("expected AwaitingException");
        } catch (AwaitingException e) {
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
