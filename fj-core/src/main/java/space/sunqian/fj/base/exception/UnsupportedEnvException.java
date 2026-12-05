package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nullable;

/**
 * Thrown when the current environment is not supported.
 *
 * @author sunqian
 */
public class UnsupportedEnvException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an exception with no message.
     */
    public UnsupportedEnvException() {
        super();
    }

    /**
     * Constructs an exception with the given message.
     *
     * @param message the given message
     */
    public UnsupportedEnvException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs an exception with the given message and cause.
     *
     * @param message the given message
     * @param cause   the given cause
     */
    public UnsupportedEnvException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an exception with the given cause.
     *
     * @param cause the given cause
     */
    public UnsupportedEnvException(@Nullable Throwable cause) {
        super(cause);
    }
}
