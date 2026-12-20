package space.sunqian.fj.base.lock;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.ThreadSafe;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Executes actions while holding a lock.
 * <p>
 * A locker instance represents one lock: every access to the protected state must go through the same instance. Other
 * accesses to that state, or actions using another locker instance, are not protected.
 * <p>
 * {@link #run(Runnable)} and {@link #call(Callable)} hold the exclusive lock. On a read-write locker this is the write
 * lock. {@link #runRead(Runnable)} and {@link #callRead(Callable)} hold the shared read lock and are available only
 * when {@link #supportsRead()} returns {@code true}. Whether operations are reentrant is determined by the
 * implementation.
 * <p>
 * Exceptions thrown by an action are wrapped in an instance of {@link LockerException} with reason
 * {@link LockerException.Reason#ACTION_FAILED}; {@link Error} is not caught.
 * <p>
 * A timeout applies only to acquiring the lock, not to running the action. A zero timeout makes one immediate attempt
 * without waiting. A negative timeout is invalid. A timeout duration too large to represent in nanoseconds is saturated
 * to {@code Long.MAX_VALUE} nanoseconds.
 *
 * @author sunqian
 */
@ThreadSafe
public interface SimpleLocker {

    /**
     * Creates a new independent {@link SimpleLocker} based on a JVM monitor.
     * <p>
     * The returned {@link SimpleLocker} is reentrant and supports exclusive operations only: it supports neither read
     * locks nor timeouts.
     *
     * @return a new monitor-based locker
     */
    static @Nonnull SimpleLocker newMonitor() {
        return SimpleLockerBack.newMonitor();
    }

    /**
     * Creates a new independent {@link SimpleLocker} based on {@link ReentrantLock}.
     * <p>
     * The returned {@link SimpleLocker} is reentrant and supports timeouts but does not support read locks.
     *
     * @return a new reentrant exclusive locker
     */
    static @Nonnull SimpleLocker newReentrant() {
        return SimpleLockerBack.newReentrant();
    }

    /**
     * Creates a new independent {@link SimpleLocker} based on {@link ReentrantReadWriteLock}.
     * <p>
     * The returned {@link SimpleLocker} is reentrant and supports both read locks and timeouts. A write lock may
     * acquire a read lock, but a read lock cannot be upgraded to a write lock.
     *
     * @return a new reentrant read-write locker
     */
    static @Nonnull SimpleLocker newReadWrite() {
        return SimpleLockerBack.newReadWrite();
    }

    /**
     * Runs the given action while holding the exclusive lock.
     *
     * @param action the action to run
     * @throws LockerException if the action fails
     */
    void run(@Nonnull Runnable action) throws LockerException;

    /**
     * Runs the given action while holding the exclusive lock, waiting at most the given time to acquire it.
     *
     * @param action  the action to run
     * @param timeout the maximum time to wait for the lock; zero means try once
     * @throws LockerException if timeouts are unsupported, the timeout is invalid, the lock cannot be acquired in time,
     *                         the thread is interrupted, or the action fails
     */
    void run(@Nonnull Runnable action, @Nonnull Duration timeout) throws LockerException;

    /**
     * Calls the given action while holding the exclusive lock and returns its result.
     *
     * @param action the action to call
     * @param <T>    the type of the result
     * @return the result of the action
     * @throws LockerException if the action fails
     */
    <T> T call(@Nonnull Callable<T> action) throws LockerException;

    /**
     * Calls the given action while holding the exclusive lock, waiting at most the given time to acquire it.
     *
     * @param action  the action to call
     * @param timeout the maximum time to wait for the lock; zero means try once
     * @param <T>     the type of the result
     * @return the result of the action
     * @throws LockerException if timeouts are unsupported, the timeout is invalid, the lock cannot be acquired in time,
     *                         the thread is interrupted, or the action fails
     */
    <T> T call(@Nonnull Callable<T> action, @Nonnull Duration timeout) throws LockerException;

    /**
     * Runs the given action while holding the shared read lock.
     *
     * @param action the action to run
     * @throws LockerException if read locks are unsupported or the action fails
     */
    void runRead(@Nonnull Runnable action) throws LockerException;

    /**
     * Runs the given action while holding the shared read lock, waiting at most the given time to acquire it.
     *
     * @param action  the action to run
     * @param timeout the maximum time to wait for the lock; zero means try once
     * @throws LockerException if read locks or timeouts are unsupported, the timeout is invalid, the lock cannot be
     *                         acquired in time, the thread is interrupted, or the action fails
     */
    void runRead(@Nonnull Runnable action, @Nonnull Duration timeout) throws LockerException;

    /**
     * Calls the given action while holding the shared read lock and returns its result.
     *
     * @param action the action to call
     * @param <T>    the type of the result
     * @return the result of the action
     * @throws LockerException if read locks are unsupported or the action fails
     */
    <T> T callRead(@Nonnull Callable<T> action) throws LockerException;

    /**
     * Calls the given action while holding the shared read lock, waiting at most the given time to acquire it.
     *
     * @param action  the action to call
     * @param timeout the maximum time to wait for the lock; zero means try once
     * @param <T>     the type of the result
     * @return the result of the action
     * @throws LockerException if read locks or timeouts are unsupported, the timeout is invalid, the lock cannot be
     *                         acquired in time, the thread is interrupted, or the action fails
     */
    <T> T callRead(@Nonnull Callable<T> action, @Nonnull Duration timeout) throws LockerException;

    /**
     * Returns whether this locker supports shared read locks.
     *
     * @return whether read operations are supported
     */
    boolean supportsRead();

    /**
     * Returns whether this locker supports timeouts.
     *
     * @return whether timeout operations are supported
     */
    boolean supportsTimeout();
}
