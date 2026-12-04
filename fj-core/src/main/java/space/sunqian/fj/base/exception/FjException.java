package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nullable;

/**
 * This is the root exception for this lib.
 *
 * @author sunqian
 */
public class FjException extends Exception {

    /**
     * Empty constructor.
     */
    public FjException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public FjException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public FjException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public FjException(@Nullable Throwable cause) {
        super(cause);
    }
}
