package space.sunqian.fj.base.lock;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;

/**
 * Shared skeleton for {@link SimpleLocker} implementations.
 */
abstract class AbstractSimpleLocker implements SimpleLocker {

    @Override
    public final void run(@Nonnull Runnable action) throws LockerException {
        runExclusive(action, null);
    }

    @Override
    public final void run(@Nonnull Runnable action, @Nonnull Duration timeout) throws LockerException {
        checkTimeout(timeout);
        runExclusive(action, timeout);
    }

    @Override
    public final <T> T call(@Nonnull Callable<T> action) throws LockerException {
        return callExclusive(action, null);
    }

    @Override
    public final <T> T call(@Nonnull Callable<T> action, @Nonnull Duration timeout) throws LockerException {
        checkTimeout(timeout);
        return callExclusive(action, timeout);
    }

    @Override
    public final void runRead(@Nonnull Runnable action) throws LockerException {
        runShared(action, null);
    }

    @Override
    public final void runRead(@Nonnull Runnable action, @Nonnull Duration timeout) throws LockerException {
        checkTimeout(timeout);
        runShared(action, timeout);
    }

    @Override
    public final <T> T callRead(@Nonnull Callable<T> action) throws LockerException {
        return callShared(action, null);
    }

    @Override
    public final <T> T callRead(@Nonnull Callable<T> action, @Nonnull Duration timeout) throws LockerException {
        checkTimeout(timeout);
        return callShared(action, timeout);
    }

    protected abstract void runExclusive(@Nonnull Runnable action, @Nullable Duration timeout) throws LockerException;

    protected abstract <T> T callExclusive(@Nonnull Callable<T> action, @Nullable Duration timeout)
            throws LockerException;

    protected abstract void runShared(@Nonnull Runnable action, @Nullable Duration timeout) throws LockerException;

    protected abstract <T> T callShared(@Nonnull Callable<T> action, @Nullable Duration timeout)
            throws LockerException;

    protected static void checkTimeout(@Nonnull Duration timeout) throws LockerException {
        if (timeout.isNegative()) {
            throw new LockerException(LockerException.Reason.INVALID_TIMEOUT);
        }
    }

    protected static void runAction(@Nonnull Runnable action) throws LockerException {
        try {
            action.run();
        } catch (Exception e) {
            throw new LockerException(LockerException.Reason.ACTION_FAILED, e);
        }
    }

    protected static <T> T callAction(@Nonnull Callable<T> action) throws LockerException {
        try {
            return action.call();
        } catch (Exception e) {
            throw new LockerException(LockerException.Reason.ACTION_FAILED, e);
        }
    }

    protected static void acquire(@Nonnull Lock lock, @Nullable Duration timeout) throws LockerException {
        if (timeout == null) {
            lock.lock();
            return;
        }
        boolean acquired;
        if (timeout.isZero()) {
            acquired = lock.tryLock();
        } else {
            try {
                acquired = lock.tryLock(toNanos(timeout), TimeUnit.NANOSECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new LockerException(LockerException.Reason.INTERRUPTED, e);
            }
        }
        if (!acquired) {
            throw new LockerException(LockerException.Reason.TIMEOUT);
        }
    }

    private static long toNanos(@Nonnull Duration timeout) {
        try {
            return timeout.toNanos();
        } catch (ArithmeticException e) {
            return Long.MAX_VALUE;
        }
    }
}
