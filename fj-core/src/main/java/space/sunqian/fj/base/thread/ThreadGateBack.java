package space.sunqian.fj.base.thread;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.base.exception.WaitException;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.AbstractQueuedSynchronizer;

final class ThreadGateBack {

    private static final int OPENED = 1;
    private static final int CLOSED = 0;

    static @Nonnull ThreadGate of() {
        return new ThreadGateImpl();
    }

    @ThreadSafe
    private static final class ThreadGateImpl implements ThreadGate {

        private final @Nonnull Sync sync = new Sync();

        @Override
        public boolean isOpened() {
            return sync.currentState() == OPENED;
        }

        @Override
        public boolean isClosed() {
            return sync.currentState() == CLOSED;
        }

        @Override
        public void open() {
            sync.releaseShared(OPENED);
        }

        @Override
        public void close() {
            sync.releaseShared(CLOSED);
        }

        @Override
        public void await() throws WaitException {
            try {
                sync.acquireSharedInterruptibly(1);
            } catch (InterruptedException e) {
                throw ThreadKit.interrupted(e);
            }
        }

        @Override
        public boolean await(long millis) throws WaitException {
            try {
                // TimeUnit.toNanos saturates overflow to Long.MAX_VALUE or Long.MIN_VALUE.
                return sync.tryAcquireSharedNanos(1, TimeUnit.MILLISECONDS.toNanos(millis));
            } catch (InterruptedException e) {
                throw ThreadKit.interrupted(e);
            }
        }

        @Override
        public boolean await(@Nonnull Duration duration) throws WaitException {
            try {
                return sync.tryAcquireSharedNanos(1, toNanos(duration));
            } catch (InterruptedException e) {
                throw ThreadKit.interrupted(e);
            }
        }
    }

    private static final class Sync extends AbstractQueuedSynchronizer {

        private Sync() {
            setState(CLOSED);
        }

        private int currentState() {
            return getState();
        }

        @Override
        protected int tryAcquireShared(int acquires) {
            return (getState() == OPENED) ? 1 : -1;
        }

        @Override
        protected boolean tryReleaseShared(int releases) {
            setState(releases);
            return releases == OPENED;
        }
    }

    private static long toNanos(@Nonnull Duration duration) {
        try {
            return duration.toNanos();
        } catch (ArithmeticException e) {
            // Saturate a duration that cannot be represented in nanoseconds.
            return duration.isNegative() ? Long.MIN_VALUE : Long.MAX_VALUE;
        }
    }

    private ThreadGateBack() {
    }
}
