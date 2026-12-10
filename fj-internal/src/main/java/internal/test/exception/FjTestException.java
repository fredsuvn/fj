package internal.test.exception;

import internal.exception.FjInternalException;
import space.sunqian.annotation.Nullable;

/**
 * Exception for tests.
 *
 * @author sunqian
 */
public class FjTestException extends FjInternalException {

    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public FjTestException() {
        super();
    }

    /**
     * Constructs an exception with the message.
     *
     * @param message the message
     */
    public FjTestException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs an exception with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public FjTestException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an exception with the cause.
     *
     * @param cause the cause
     */
    public FjTestException(@Nullable Throwable cause) {
        super(cause);
    }
}
