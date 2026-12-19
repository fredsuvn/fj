package space.sunqian.fj.base.string;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.FjRuntimeException;

/**
 * Exception thrown when a name formatting or mapping operation fails.
 *
 * @author sunqian
 */
public class NameFormatException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public NameFormatException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public NameFormatException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public NameFormatException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public NameFormatException(@Nullable Throwable cause) {
        super(cause);
    }
}
