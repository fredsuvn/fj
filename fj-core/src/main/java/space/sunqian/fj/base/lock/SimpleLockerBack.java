package space.sunqian.fj.base.lock;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Creates and implements {@link SimpleLocker}.
 */
final class SimpleLockerBack {

    static @Nonnull SimpleLocker newMonitor() {
        return new MonitorLocker();
    }

    static @Nonnull SimpleLocker newReentrant() {
        return new ReentrantLocker();
    }

    static @Nonnull SimpleLocker newReadWrite() {
        return new ReadWriteLocker();
    }

    @ThreadSafe
    abstract static class AbstractSimpleLocker implements SimpleLocker {

        @Override
        public final void run(@Nonnull Runnable action) throws LockException {
            runExclusive(action, null);
        }

        @Override
        public final void run(@Nonnull Runnable action, @Nonnull Duration timeout) throws LockException {
            checkTimeout(timeout);
            runExclusive(action, timeout);
        }

        @Override
        public final <T> T call(@Nonnull Callable<T> action) throws LockException {
            return callExclusive(action, null);
        }

        @Override
        public final <T> T call(@Nonnull Callable<T> action, @Nonnull Duration timeout) throws LockException {
            checkTimeout(timeout);
            return callExclusive(action, timeout);
        }

        @Override
        public final void runRead(@Nonnull Runnable action) throws LockException {
            runShared(action, null);
        }

        @Override
        public final void runRead(@Nonnull Runnable action, @Nonnull Duration timeout) throws LockException {
            checkTimeout(timeout);
            runShared(action, timeout);
        }

        @Override
        public final <T> T callRead(@Nonnull Callable<T> action) throws LockException {
            return callShared(action, null);
        }

        @Override
        public final <T> T callRead(@Nonnull Callable<T> action, @Nonnull Duration timeout) throws LockException {
            checkTimeout(timeout);
            return callShared(action, timeout);
        }

        protected abstract void runExclusive(
            @Nonnull Runnable action, @Nullable Duration timeout
        ) throws LockException;

        protected abstract <T> T callExclusive(@Nonnull Callable<T> action, @Nullable Duration timeout)
            throws LockException;

        protected abstract void runShared(@Nonnull Runnable action, @Nullable Duration timeout) throws LockException;

        protected abstract <T> T callShared(@Nonnull Callable<T> action, @Nullable Duration timeout)
            throws LockException;

        protected static void checkTimeout(@Nonnull Duration timeout) throws LockException {
            if (timeout.isNegative()) {
                throw new LockException(LockException.Reason.INVALID_TIMEOUT);
            }
        }

        protected static void runAction(@Nonnull Runnable action) throws LockException {
            try {
                action.run();
            } catch (Exception e) {
                throw new LockException(LockException.Reason.ACTION_FAILED, e);
            }
        }

        protected static <T> T callAction(@Nonnull Callable<T> action) throws LockException {
            try {
                return action.call();
            } catch (Exception e) {
                throw new LockException(LockException.Reason.ACTION_FAILED, e);
            }
        }

        protected static void acquire(@Nonnull Lock lock, @Nullable Duration timeout) throws LockException {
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
                    throw new LockException(LockException.Reason.INTERRUPTED, e);
                }
            }
            if (!acquired) {
                throw new LockException(LockException.Reason.TIMEOUT);
            }
        }

        private static long toNanos(@Nonnull Duration timeout) {
            try {
                return timeout.toNanos();
            } catch (ArithmeticException e) {
                // Negative timeouts were rejected by checkTimeout; saturate positive overflow to Long.MAX_VALUE.
                return Long.MAX_VALUE;
            }
        }
    }

    @ThreadSafe
    private static final class MonitorLocker extends AbstractSimpleLocker {

        private final @Nonnull Object monitor = new Object();

        @Override
        public boolean supportsRead() {
            return false;
        }

        @Override
        public boolean supportsTimeout() {
            return false;
        }

        @Override
        protected void runExclusive(@Nonnull Runnable action, @Nullable Duration timeout) throws LockException {
            if (timeout != null) {
                throw new LockException(LockException.Reason.UNSUPPORTED_TIMEOUT);
            }
            synchronized (monitor) {
                runAction(action);
            }
        }

        @Override
        protected <T> T callExclusive(@Nonnull Callable<T> action, @Nullable Duration timeout)
            throws LockException {
            if (timeout != null) {
                throw new LockException(LockException.Reason.UNSUPPORTED_TIMEOUT);
            }
            synchronized (monitor) {
                return callAction(action);
            }
        }

        @Override
        protected void runShared(@Nonnull Runnable action, @Nullable Duration timeout) throws LockException {
            throw new LockException(LockException.Reason.UNSUPPORTED_READ);
        }

        @Override
        protected <T> T callShared(@Nonnull Callable<T> action, @Nullable Duration timeout) throws LockException {
            throw new LockException(LockException.Reason.UNSUPPORTED_READ);
        }
    }

    @ThreadSafe
    private static final class ReentrantLocker extends AbstractSimpleLocker {

        private final @Nonnull ReentrantLock lock = new ReentrantLock();

        @Override
        public boolean supportsRead() {
            return false;
        }

        @Override
        public boolean supportsTimeout() {
            return true;
        }

        @Override
        protected void runExclusive(@Nonnull Runnable action, @Nullable Duration timeout) throws LockException {
            acquire(lock, timeout);
            try {
                runAction(action);
            } finally {
                lock.unlock();
            }
        }

        @Override
        protected <T> T callExclusive(@Nonnull Callable<T> action, @Nullable Duration timeout)
            throws LockException {
            acquire(lock, timeout);
            try {
                return callAction(action);
            } finally {
                lock.unlock();
            }
        }

        @Override
        protected void runShared(@Nonnull Runnable action, @Nullable Duration timeout) throws LockException {
            throw new LockException(LockException.Reason.UNSUPPORTED_READ);
        }

        @Override
        protected <T> T callShared(@Nonnull Callable<T> action, @Nullable Duration timeout) throws LockException {
            throw new LockException(LockException.Reason.UNSUPPORTED_READ);
        }
    }

    @ThreadSafe
    private static final class ReadWriteLocker extends AbstractSimpleLocker {

        private final @Nonnull ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

        @Override
        public boolean supportsRead() {
            return true;
        }

        @Override
        public boolean supportsTimeout() {
            return true;
        }

        @Override
        protected void runExclusive(@Nonnull Runnable action, @Nullable Duration timeout) throws LockException {
            Lock writeLock = lock.writeLock();
            acquire(writeLock, timeout);
            try {
                runAction(action);
            } finally {
                writeLock.unlock();
            }
        }

        @Override
        protected <T> T callExclusive(@Nonnull Callable<T> action, @Nullable Duration timeout)
            throws LockException {
            Lock writeLock = lock.writeLock();
            acquire(writeLock, timeout);
            try {
                return callAction(action);
            } finally {
                writeLock.unlock();
            }
        }

        @Override
        protected void runShared(@Nonnull Runnable action, @Nullable Duration timeout) throws LockException {
            Lock readLock = lock.readLock();
            acquire(readLock, timeout);
            try {
                runAction(action);
            } finally {
                readLock.unlock();
            }
        }

        @Override
        protected <T> T callShared(@Nonnull Callable<T> action, @Nullable Duration timeout)
            throws LockException {
            Lock readLock = lock.readLock();
            acquire(readLock, timeout);
            try {
                return callAction(action);
            } finally {
                readLock.unlock();
            }
        }
    }

    private SimpleLockerBack() {
    }
}
