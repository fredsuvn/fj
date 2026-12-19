package space.sunqian.fj.base.date;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.FjRuntimeException;

/**
 * Exception thrown by date and time operations.
 *
 * @author sunqian
 */
public class DateException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public DateException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public DateException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public DateException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public DateException(@Nullable Throwable cause) {
        super(null, cause);
    }
}
