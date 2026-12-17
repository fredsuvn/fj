package tests.core.base.thread;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.exception.AwaitingException;
import space.sunqian.fj.base.thread.ThreadKit;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class ThreadKitTest {

    private static final long SLEEP_MILLIS = 50;
    private static final long MIN_SLEEP_NANOS = TimeUnit.MILLISECONDS.toNanos(SLEEP_MILLIS / 2);

    @Test
    public void testSleepMillis() {
        long start = System.nanoTime();
        ThreadKit.sleep(SLEEP_MILLIS);
        assertTrue(System.nanoTime() - start >= MIN_SLEEP_NANOS);
    }

    @Test
    public void testSleepDuration() {
        long start = System.nanoTime();
        ThreadKit.sleep(Duration.ofMillis(SLEEP_MILLIS));
        assertTrue(System.nanoTime() - start >= MIN_SLEEP_NANOS);
    }

    @Test
    public void testSleepMillisInterrupted() {
        Thread.currentThread().interrupt();
        try {
            ThreadKit.sleep(1);
            fail("expected AwaitingException");
        } catch (AwaitingException e) {
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    public void testSleepDurationInterrupted() {
        Thread.currentThread().interrupt();
        try {
            ThreadKit.sleep(Duration.ofMillis(1));
            fail("expected AwaitingException");
        } catch (AwaitingException e) {
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
