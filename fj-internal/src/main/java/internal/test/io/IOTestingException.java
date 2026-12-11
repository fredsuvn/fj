package internal.test.io;

import internal.test.exception.FjTestException;
import space.sunqian.annotation.Nullable;

/**
 * Exception for I/O tests.
 *
 * @author sunqian
 */
public class IOTestingException extends FjTestException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public IOTestingException() {
        super();
    }

    /**
     * Constructs an exception with the message.
     *
     * @param message the message
     */
    public IOTestingException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs an exception with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public IOTestingException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an exception with the cause.
     *
     * @param cause the cause
     */
    public IOTestingException(@Nullable Throwable cause) {
        super(cause);
    }
}
