package space.sunqian.fj.base.lock;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Creates and implements {@link SimpleLocker}.
 */
final class SimpleLockerBack {

    private SimpleLockerBack() {
    }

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
        protected void runExclusive(@Nonnull Runnable action, @Nullable Duration timeout) throws LockerException {
            if (timeout != null) {
                throw new LockerException(LockerException.Reason.UNSUPPORTED_TIMEOUT);
            }
            synchronized (monitor) {
                runAction(action);
            }
        }

        @Override
        protected <T> T callExclusive(@Nonnull Callable<T> action, @Nullable Duration timeout)
                throws LockerException {
            if (timeout != null) {
                throw new LockerException(LockerException.Reason.UNSUPPORTED_TIMEOUT);
            }
            synchronized (monitor) {
                return callAction(action);
            }
        }

        @Override
        protected void runShared(@Nonnull Runnable action, @Nullable Duration timeout) throws LockerException {
            throw new LockerException(LockerException.Reason.UNSUPPORTED_READ);
        }

        @Override
        protected <T> T callShared(@Nonnull Callable<T> action, @Nullable Duration timeout) throws LockerException {
            throw new LockerException(LockerException.Reason.UNSUPPORTED_READ);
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
        protected void runExclusive(@Nonnull Runnable action, @Nullable Duration timeout) throws LockerException {
            acquire(lock, timeout);
            try {
                runAction(action);
            } finally {
                lock.unlock();
            }
        }

        @Override
        protected <T> T callExclusive(@Nonnull Callable<T> action, @Nullable Duration timeout)
                throws LockerException {
            acquire(lock, timeout);
            try {
                return callAction(action);
            } finally {
                lock.unlock();
            }
        }

        @Override
        protected void runShared(@Nonnull Runnable action, @Nullable Duration timeout) throws LockerException {
            throw new LockerException(LockerException.Reason.UNSUPPORTED_READ);
        }

        @Override
        protected <T> T callShared(@Nonnull Callable<T> action, @Nullable Duration timeout) throws LockerException {
            throw new LockerException(LockerException.Reason.UNSUPPORTED_READ);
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
        protected void runExclusive(@Nonnull Runnable action, @Nullable Duration timeout) throws LockerException {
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
                throws LockerException {
            Lock writeLock = lock.writeLock();
            acquire(writeLock, timeout);
            try {
                return callAction(action);
            } finally {
                writeLock.unlock();
            }
        }

        @Override
        protected void runShared(@Nonnull Runnable action, @Nullable Duration timeout) throws LockerException {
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
                throws LockerException {
            Lock readLock = lock.readLock();
            acquire(readLock, timeout);
            try {
                return callAction(action);
            } finally {
                readLock.unlock();
            }
        }
    }
}
