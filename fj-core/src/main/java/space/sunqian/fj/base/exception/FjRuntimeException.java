package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nullable;

/**
 * This is the root runtime exception for this lib.
 *
 * @author sunqian
 */
public class FjRuntimeException extends RuntimeException {

    /**
     * Empty constructor.
     */
    public FjRuntimeException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public FjRuntimeException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public FjRuntimeException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public FjRuntimeException(@Nullable Throwable cause) {
        super(cause);
    }
}
