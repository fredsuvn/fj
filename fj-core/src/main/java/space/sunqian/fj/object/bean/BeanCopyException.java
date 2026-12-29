package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nullable;

/**
 * Exception for bean property copy operations.
 *
 * @author sunqian
 */
public class BeanCopyException extends BeanException {

    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public BeanCopyException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public BeanCopyException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public BeanCopyException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public BeanCopyException(@Nullable Throwable cause) {
        super(cause);
    }
}
