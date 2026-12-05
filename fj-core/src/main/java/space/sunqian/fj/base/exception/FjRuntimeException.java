package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nullable;

/**
 * The root runtime exception to this library.
 *
 * @author sunqian
 */
public class FjRuntimeException extends RuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an exception with no message.
     */
    public FjRuntimeException() {
        super();
    }

    /**
     * Constructs an exception with the given message.
     *
     * @param message the given message
     */
    public FjRuntimeException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs an exception with the given message and cause.
     *
     * @param message the given message
     * @param cause   the given cause
     */
    public FjRuntimeException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an exception with the given cause.
     *
     * @param cause the given cause
     */
    public FjRuntimeException(@Nullable Throwable cause) {
        super(cause);
    }
}
