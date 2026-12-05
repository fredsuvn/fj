package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nullable;

/**
 * The root checked exception to this library.
 *
 * @author sunqian
 */
public class FjException extends Exception {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an exception with no message.
     */
    public FjException() {
        super();
    }

    /**
     * Constructs an exception with the given message.
     *
     * @param message the given message
     */
    public FjException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs an exception with the given message and cause.
     *
     * @param message the given message
     * @param cause   the given cause
     */
    public FjException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an exception with the given cause.
     *
     * @param cause the given cause
     */
    public FjException(@Nullable Throwable cause) {
        super(cause);
    }
}
