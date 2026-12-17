package space.sunqian.fj.base.lock;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.FjRuntimeException;

/**
 * The exception thrown by locker operations.
 * <p>
 * The {@link #reason()} classifies the failure, and {@link #getCause()} keeps the original exception when there is
 * one.
 *
 * @author sunqian
 */
public class LockerException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * The reason why a locker operation failed.
     *
     * @author sunqian
     */
    public enum Reason {

        /**
         * The locker does not support shared read locks.
         */
        UNSUPPORTED_READ,

        /**
         * The locker does not support timeouts.
         */
        UNSUPPORTED_TIMEOUT,

        /**
         * The timeout is negative.
         */
        INVALID_TIMEOUT,

        /**
         * The lock was not acquired before the timeout elapsed.
         */
        TIMEOUT,

        /**
         * The thread was interrupted while waiting for the lock.
         */
        INTERRUPTED,

        /**
         * The action threw an exception.
         */
        ACTION_FAILED
    }

    private final @Nonnull Reason reason;

    /**
     * Constructs an exception with the given reason.
     *
     * @param reason the reason why the locker operation failed
     */
    public LockerException(@Nonnull Reason reason) {
        this(reason, null);
    }

    /**
     * Constructs an exception with the given reason and cause.
     *
     * @param reason the reason why the locker operation failed
     * @param cause  the original exception, or {@code null} when there is no cause
     */
    public LockerException(@Nonnull Reason reason, @Nullable Throwable cause) {
        super(cause);
        this.reason = reason;
    }

    /**
     * Returns the reason why the locker operation failed.
     *
     * @return the failure reason
     */
    public @Nonnull Reason reason() {
        return reason;
    }

    /**
     * Returns whether this exception has the given reason.
     *
     * @param reason the reason to check
     * @return whether this exception has the given reason
     */
    public boolean hasReason(@Nonnull Reason reason) {
        return this.reason == reason;
    }
}
