package tests.core.base.thread;

import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.exception.WaitException;
import space.sunqian.fj.base.thread.ThreadKit;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class ThreadTest {

    private static final long SLEEP_MILLIS = 50;
    private static final long MIN_SLEEP_NANOS = TimeUnit.MILLISECONDS.toNanos(SLEEP_MILLIS / 2);

    @ParameterizedTest
    @MethodSource("sleeps")
    public void testSleepBlocks(Runnable sleep) {
        long start = System.nanoTime();
        sleep.run();
        assertTrue(System.nanoTime() - start >= MIN_SLEEP_NANOS);
    }

    @ParameterizedTest
    @MethodSource("sleeps")
    public void testInterruptedSleep(Runnable sleep) {
        Thread.currentThread().interrupt();
        try {
            sleep.run();
            fail("expected WaitException");
        } catch (WaitException e) {
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @ParameterizedTest
    @MethodSource("invalidSleeps")
    public void testRejectsInvalidSleep(Executable sleep, Class<? extends Throwable> expected) {
        assertThrows(expected, sleep);
    }

    private static Stream<Runnable> sleeps() {
        return Stream.of(
            () -> ThreadKit.sleep(SLEEP_MILLIS),
            () -> ThreadKit.sleep(Duration.ofMillis(SLEEP_MILLIS))
        );
    }

    private static Stream<Arguments> invalidSleeps() {
        return Stream.of(
            Arguments.of((Executable) () -> ThreadKit.sleep(-1L), IllegalArgumentException.class),
            Arguments.of(
                (Executable) () -> ThreadKit.sleep(Duration.ofMillis(-1)),
                IllegalArgumentException.class
            ),
            Arguments.of(
                (Executable) () -> ThreadKit.sleep(Duration.ofNanos(-1)),
                IllegalArgumentException.class
            ),
            Arguments.of(
                (Executable) () -> ThreadKit.sleep(Duration.ofSeconds(Long.MAX_VALUE)),
                ArithmeticException.class
            )
        );
    }
}
