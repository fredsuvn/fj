package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nullable;

/**
 * Thrown when the execution reaches a point that should be unreachable.
 *
 * @author sunqian
 */
public class UnreachablePointException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an exception with no message.
     */
    public UnreachablePointException() {
        super();
    }

    /**
     * Constructs an exception with the given message.
     *
     * @param message the given message
     */
    public UnreachablePointException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs an exception with the given message and cause.
     *
     * @param message the given message
     * @param cause   the given cause
     */
    public UnreachablePointException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an exception with the given cause.
     *
     * @param cause the given cause
     */
    public UnreachablePointException(@Nullable Throwable cause) {
        super(cause);
    }
}
