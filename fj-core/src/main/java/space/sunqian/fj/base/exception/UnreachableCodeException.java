package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nullable;

/**
 * Thrown when execution reaches code that should be unreachable.
 *
 * @author sunqian
 */
public class UnreachableCodeException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an exception with no message.
     */
    public UnreachableCodeException() {
        super();
    }

    /**
     * Constructs an exception with the given message.
     *
     * @param message the given message
     */
    public UnreachableCodeException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs an exception with the given message and cause.
     *
     * @param message the given message
     * @param cause   the given cause
     */
    public UnreachableCodeException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an exception with the given cause.
     *
     * @param cause the given cause
     */
    public UnreachableCodeException(@Nullable Throwable cause) {
        super(cause);
    }
}
