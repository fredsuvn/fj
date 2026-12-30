package space.sunqian.fj.collect;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.FjRuntimeException;

/**
 * Exception for collection generation operations, thrown when a supported collection type cannot be instantiated.
 *
 * @author sunqian
 */
public class CollectionException extends FjRuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public CollectionException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public CollectionException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public CollectionException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public CollectionException(@Nullable Throwable cause) {
        super(cause);
    }
}
