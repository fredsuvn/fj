package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nullable;

/**
 * Exception for bean building.
 *
 * @author sunqian
 */
public class BeanBuilderException extends BeanException {

    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public BeanBuilderException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public BeanBuilderException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public BeanBuilderException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public BeanBuilderException(@Nullable Throwable cause) {
        super(cause);
    }
}
