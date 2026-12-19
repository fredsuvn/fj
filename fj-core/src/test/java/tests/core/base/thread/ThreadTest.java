package tests.core.base.thread;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.exception.WaitException;
import space.sunqian.fj.base.thread.ThreadKit;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class ThreadTest {

    private static final long SLEEP_MILLIS = 50;
    private static final long MIN_SLEEP_NANOS = TimeUnit.MILLISECONDS.toNanos(SLEEP_MILLIS / 2);

    @Test
    public void testSleep() {
        {
            // sleeping for milliseconds blocks for at least half the requested duration
            long start = System.nanoTime();
            ThreadKit.sleep(SLEEP_MILLIS);
            assertTrue(System.nanoTime() - start >= MIN_SLEEP_NANOS);
        }
        {
            // sleeping for a duration blocks for at least half the requested duration
            long start = System.nanoTime();
            ThreadKit.sleep(Duration.ofMillis(SLEEP_MILLIS));
            assertTrue(System.nanoTime() - start >= MIN_SLEEP_NANOS);
        }
        {
            // interrupting a millisecond sleep throws WaitException and preserves the interrupt flag
            Thread.currentThread().interrupt();
            try {
                ThreadKit.sleep(1);
                fail("expected WaitException");
            } catch (WaitException e) {
                assertTrue(Thread.currentThread().isInterrupted());
            } finally {
                Thread.interrupted();
            }
        }
        {
            // interrupting a duration sleep throws WaitException and preserves the interrupt flag
            Thread.currentThread().interrupt();
            try {
                ThreadKit.sleep(Duration.ofMillis(1));
                fail("expected WaitException");
            } catch (WaitException e) {
                assertTrue(Thread.currentThread().isInterrupted());
            } finally {
                Thread.interrupted();
            }
        }
        {
            // invalid and overflowing sleeps are rejected
            assertThrows(IllegalArgumentException.class, () -> ThreadKit.sleep(-1L));
            assertThrows(IllegalArgumentException.class, () -> ThreadKit.sleep(Duration.ofMillis(-1)));
            assertThrows(ArithmeticException.class, () -> ThreadKit.sleep(Duration.ofSeconds(Long.MAX_VALUE)));
        }
    }
}
