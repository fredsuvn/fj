package space.sunqian.fj.base.thread;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.base.exception.WaitException;

import java.time.Duration;

/**
 * This interface represents a gate that can block or continue the current thread. It has two states: opened and closed.
 * If it is closed, its {@code await} methods block the current thread until the state becomes opened, or until their
 * timeout elapses.
 * <p>
 * This interface is thread-safe, and its initialized state is closed.
 * <p>
 * A timeout too large to represent in nanoseconds is saturated to {@code Long.MAX_VALUE} nanoseconds; a negative
 * timeout too small to represent in nanoseconds is saturated to {@code Long.MIN_VALUE} nanoseconds.
 *
 * @author sunqian
 */
@ThreadSafe
public interface ThreadGate {

    /**
     * Returns a new {@link ThreadGate}.
     *
     * @return a new {@link ThreadGate}
     */
    static @Nonnull ThreadGate of() {
        return ThreadGateBack.of();
    }

    /**
     * Returns whether this thread gate is opened.
     *
     * @return whether this thread gate is opened
     */
    boolean isOpened();

    /**
     * Returns whether this thread gate is closed.
     *
     * @return whether this thread gate is closed
     */
    boolean isClosed();

    /**
     * Opens this thread gate.
     */
    void open();

    /**
     * Closes this thread gate.
     */
    void close();

    /**
     * Blocks the current thread until this thread gate is opened.
     *
     * @throws WaitException if the current thread is interrupted or an error occurs while awaiting
     */
    void await() throws WaitException;

    /**
     * Blocks the current thread until this thread gate is opened, or the specified waiting time elapses. Returns
     * {@code true} if this thread gate becomes opened and {@code false} if the waiting time elapsed.
     *
     * @param millis the maximum milliseconds to wait
     * @return {@code true} if this thread gate becomes opened and {@code false} if the waiting time elapsed
     * @throws WaitException if the current thread is interrupted or an error occurs while awaiting
     */
    boolean await(long millis) throws WaitException;

    /**
     * Blocks the current thread until this thread gate is opened, or the specified waiting time elapses. Returns
     * {@code true} if this thread gate becomes opened and {@code false} if the waiting time elapsed.
     *
     * @param duration the maximum time to wait
     * @return {@code true} if this thread gate becomes opened and {@code false} if the waiting time elapsed
     * @throws WaitException if the current thread is interrupted or an error occurs while awaiting
     */
    boolean await(@Nonnull Duration duration) throws WaitException;
}
