package space.sunqian.fj.base.logging;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.FjRuntimeException;

/**
 * Thrown when a log message cannot be written and its failure report cannot be written to the same appender. The
 * original logging failure is retained in the exception chain.
 *
 * @author sunqian
 */
public class LoggingException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an exception with no message.
     */
    public LoggingException() {
        super();
    }

    /**
     * Constructs an exception with the given message.
     *
     * @param message the given message
     */
    public LoggingException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs an exception with the given message and cause.
     *
     * @param message the given message
     * @param cause   the given cause
     */
    public LoggingException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an exception with the given cause.
     *
     * @param cause the given cause
     */
    public LoggingException(@Nullable Throwable cause) {
        super(cause);
    }
}
