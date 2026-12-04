package space.sunqian.fj.base.number;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.FjRuntimeException;

/**
 * Extension for number operations.
 *
 * @author sunqian
 */
public class NumberException extends FjRuntimeException {

    /**
     * Empty constructor.
     */
    public NumberException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public NumberException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public NumberException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public NumberException(@Nullable Throwable cause) {
        super(null, cause);
    }
}
