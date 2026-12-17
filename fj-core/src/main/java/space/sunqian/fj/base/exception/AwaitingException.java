package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nullable;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

/**
 * Thrown when an await operation fails; the original exception is available from {@link #getCause()}.
 *
 * @author sunqian
 */
public class AwaitingException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an exception with no message.
     */
    public AwaitingException() {
        super();
    }

    /**
     * Constructs an exception with the given message.
     *
     * @param message the given message
     */
    public AwaitingException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs an exception with the given message and cause.
     *
     * @param message the given message
     * @param cause   the given cause
     */
    public AwaitingException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an exception with the given cause.
     *
     * @param cause the given cause
     */
    public AwaitingException(@Nullable Throwable cause) {
        super(cause);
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
}
