package tests.core.base.thread;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.exception.AwaitingException;
import space.sunqian.fj.base.thread.ThreadKit;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class ThreadKitTest {

    @Test
    public void testSleepMillis() {
        long start = System.nanoTime();
        ThreadKit.sleep(10);
        assertTrue(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) >= 10);
    }

    @Test
    public void testSleepDuration() {
        long start = System.nanoTime();
        ThreadKit.sleep(Duration.ofMillis(10));
        assertTrue(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) >= 10);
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
