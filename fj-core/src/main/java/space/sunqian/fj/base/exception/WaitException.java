package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

/**
 * Thrown when a waiting operation fails; the original exception is available from {@link #getCause()}.
 * <p>
 * The {@link #reason()} classifies the failure; it is derived from the direct cause when no reason is given
 * explicitly.
 *
 * @author sunqian
 */
public class WaitException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * The reason why a waiting operation failed.
     *
     * @author sunqian
     */
    public enum Reason {

        /**
         * The waiting operation was cancelled.
         */
        CANCELLED,

        /**
         * The awaited task failed.
         */
        EXECUTION_FAILED,

        /**
         * The waiting thread was interrupted.
         */
        INTERRUPTED,

        /**
         * The waiting operation timed out.
         */
        TIMEOUT,

        /**
         * The failure has another cause, or no cause is available.
         */
        OTHER
    }

    private final @Nonnull Reason reason;

    /**
     * Constructs an exception with no message and reason {@link Reason#OTHER}.
     */
    public WaitException() {
        super();
        this.reason = Reason.OTHER;
    }

    /**
     * Constructs an exception with the given message and reason {@link Reason#OTHER}.
     *
     * @param message the given message
     */
    public WaitException(@Nullable String message) {
        super(message);
        this.reason = Reason.OTHER;
    }

    /**
     * Constructs an exception with the given message and cause.
     *
     * @param message the given message
     * @param cause   the given cause
     */
    public WaitException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
        this.reason = reasonOf(cause);
    }

    /**
     * Constructs an exception with the given cause.
     *
     * @param cause the given cause
     */
    public WaitException(@Nullable Throwable cause) {
        super(cause);
        this.reason = reasonOf(cause);
    }

    /**
     * Constructs an exception with the given reason.
     *
     * @param reason the reason why the waiting operation failed
     */
    public WaitException(@Nonnull Reason reason) {
        super();
        this.reason = reason;
    }

    /**
     * Constructs an exception with the given reason and cause.
     *
     * @param reason the reason why the waiting operation failed
     * @param cause  the original exception, or {@code null} when there is no cause
     */
    public WaitException(@Nonnull Reason reason, @Nullable Throwable cause) {
        super(cause);
        this.reason = reason;
    }

    /**
     * Returns the reason why the waiting operation failed.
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

    /**
     * Returns whether this exception was caused by an instance of {@link CancellationException}.
     *
     * @return whether this exception was caused by an instance of {@link CancellationException}
     */
    public boolean isCausedByCancellation() {
        return getCause() instanceof CancellationException;
    }

    /**
     * Returns whether this exception was caused by an instance of {@link ExecutionException}.
     *
     * @return whether this exception was caused by an instance of {@link ExecutionException}
     */
    public boolean isCausedByExecution() {
        return getCause() instanceof ExecutionException;
    }

    /**
     * Returns whether this exception was caused by an instance of {@link InterruptedException}.
     *
     * @return whether this exception was caused by an instance of {@link InterruptedException}
     */
    public boolean isCausedByInterruption() {
        return getCause() instanceof InterruptedException;
    }

    /**
     * Returns whether this exception was caused by an instance of {@link TimeoutException}.
     *
     * @return whether this exception was caused by an instance of {@link TimeoutException}
     */
    public boolean isCausedByTimeout() {
        return getCause() instanceof TimeoutException;
    }

    private static @Nonnull Reason reasonOf(@Nullable Throwable cause) {
        if (cause instanceof CancellationException) {
            return Reason.CANCELLED;
        }
        if (cause instanceof ExecutionException) {
            return Reason.EXECUTION_FAILED;
        }
        if (cause instanceof InterruptedException) {
            return Reason.INTERRUPTED;
        }
        if (cause instanceof TimeoutException) {
            return Reason.TIMEOUT;
        }
        return Reason.OTHER;
    }
}
