package space.sunqian.fj.object.builder;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.object.ObjectException;

/**
 * Exception for object creation and building.
 *
 * @author sunqian
 */
public class BuilderException extends ObjectException {

    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public BuilderException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public BuilderException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public BuilderException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public BuilderException(@Nullable Throwable cause) {
        super(cause);
    }
}
