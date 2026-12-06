package space.sunqian.fj.base.thread;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.base.exception.AwaitingException;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.AbstractQueuedSynchronizer;

@ThreadSafe
final class ThreadGateBack implements ThreadGate {

    static @Nonnull ThreadGate of() {
        return new ThreadGateBack();
    }

    private static final int OPENED = 1;
    private static final int CLOSED = 0;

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
    public void await() throws AwaitingException {
        try {
            sync.acquireSharedInterruptibly(1);
        } catch (InterruptedException e) {
            throw ThreadKit.interrupted(e);
        }
    }

    @Override
    public boolean await(long millis) throws AwaitingException {
        try {
            return sync.tryAcquireSharedNanos(1, TimeUnit.MILLISECONDS.toNanos(millis));
        } catch (InterruptedException e) {
            throw ThreadKit.interrupted(e);
        }
    }

    @Override
    public boolean await(@Nonnull Duration duration) throws AwaitingException {
        try {
            return sync.tryAcquireSharedNanos(1, duration.toNanos());
        } catch (InterruptedException e) {
            throw ThreadKit.interrupted(e);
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
}
