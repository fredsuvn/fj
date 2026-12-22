package space.sunqian.fj.base.thread;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.exception.WaitException;

import java.time.Duration;

/**
 * Utilities for threads.
 *
 * @author sunqian
 */
public final class ThreadKit {

    /**
     * Sleeps the current thread for the given milliseconds.
     *
     * @param millis the given milliseconds; must not be negative
     * @throws WaitException            if the current thread is interrupted
     * @throws IllegalArgumentException if {@code millis} is negative
     */
    public static void sleep(long millis) throws WaitException, IllegalArgumentException {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            throw interrupted(e);
        }
    }

    /**
     * Sleeps the current thread for the given duration.
     * <p>
     * The {@code millis} and sub-millisecond {@code nanos} parts are computed separately, so the sleep time matches the
     * given duration as closely as {@link Thread#sleep(long, int)} allows.
     *
     * @param duration the given duration; must not be negative
     * @throws WaitException            if the current thread is interrupted
     * @throws IllegalArgumentException if {@code duration} is negative
     * @throws ArithmeticException      if the duration cannot be represented in milliseconds
     */
    public static void sleep(
        @Nonnull Duration duration
    ) throws WaitException, IllegalArgumentException, ArithmeticException {
        if (duration.isNegative()) {
            throw new IllegalArgumentException("Duration must not be negative");
        }
        long millis = duration.toMillis();
        int nanos = duration.getNano() % 1_000_000;
        try {
            Thread.sleep(millis, nanos);
        } catch (InterruptedException e) {
            throw interrupted(e);
        }
    }

    /**
     * Returns a new {@link WaitException} wrapping the given interruption, after restoring the interrupt status of the
     * current thread.
     *
     * @param e the given interruption
     * @return a new {@link WaitException} wrapping the given interruption
     */
    static @Nonnull WaitException interrupted(@Nonnull InterruptedException e) {
        Thread.currentThread().interrupt();
        return new WaitException(e);
    }

    private ThreadKit() {
    }
}
