package internal.exception;

import space.sunqian.annotation.Nullable;

/**
 * Exception thrown by the internal module.
 *
 * @author sunqian
 */
public class FjInternalException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public FjInternalException() {
        super();
    }

    /**
     * Constructs an exception with the message.
     *
     * @param message the message
     */
    public FjInternalException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs an exception with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public FjInternalException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an exception with the cause.
     *
     * @param cause the cause
     */
    public FjInternalException(@Nullable Throwable cause) {
        super(cause);
    }
}
