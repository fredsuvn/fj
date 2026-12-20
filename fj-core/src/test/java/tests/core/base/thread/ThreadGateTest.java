package tests.core.base.thread;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.exception.WaitException;
import space.sunqian.fj.base.thread.ThreadGate;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class ThreadGateTest {

    @Test
    public void testState() {
        ThreadGate gate = ThreadGate.of();
        {
            // the initial state is closed
            assertFalse(gate.isOpened());
            assertTrue(gate.isClosed());
        }
        {
            // opening and closing update the state
            gate.open();
            assertTrue(gate.isOpened());
            assertFalse(gate.isClosed());
            gate.close();
            assertFalse(gate.isOpened());
            assertTrue(gate.isClosed());
        }
    }

    @Test
    public void testAwaitReleasedByOpen() throws Exception {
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

    @ParameterizedTest
    @MethodSource("timedAwaits")
    public void testAwaitTimeout(TimedAwait await) {
        ThreadGate gate = ThreadGate.of();
        assertFalse(await.await(gate));

        gate.open();
        assertTrue(await.await(gate));

        gate.close();
        assertFalse(await.await(gate));
    }

    @ParameterizedTest
    @MethodSource("interruptibleAwaits")
    public void testAwaitInterrupted(InterruptibleAwait await) {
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

    @ParameterizedTest
    @MethodSource("overflowDurations")
    public void testAwaitDurationOverflow(Duration duration, boolean opened, boolean expected) {
        ThreadGate gate = ThreadGate.of();
        if (opened) {
            gate.open();
        }
        assertEquals(expected, gate.await(duration));
    }

    private static Stream<TimedAwait> timedAwaits() {
        return Stream.of(
            gate -> gate.await(1),
            gate -> gate.await(Duration.ofMillis(1))
        );
    }

    private static Stream<InterruptibleAwait> interruptibleAwaits() {
        return Stream.of(
            gate -> gate.await(),
            gate -> gate.await(1_000),
            gate -> gate.await(Duration.ofSeconds(1))
        );
    }

    private static Stream<Arguments> overflowDurations() {
        return Stream.of(
            Arguments.of(Duration.ofSeconds(Long.MAX_VALUE), true, true),
            Arguments.of(Duration.ofSeconds(Long.MIN_VALUE), false, false)
        );
    }

    @FunctionalInterface
    private interface TimedAwait {

        boolean await(ThreadGate gate);
    }

    @FunctionalInterface
    private interface InterruptibleAwait {

        void await(ThreadGate gate);
    }
}
