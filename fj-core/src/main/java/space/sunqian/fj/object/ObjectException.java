package space.sunqian.fj.object;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.FjRuntimeException;

/**
 * Base exception for object errors.
 *
 * @author sunqian
 */
public class ObjectException extends FjRuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public ObjectException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public ObjectException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public ObjectException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public ObjectException(@Nullable Throwable cause) {
        super(cause);
    }
}
