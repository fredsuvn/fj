package space.sunqian.fj.base.system;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.FjRuntimeException;

/**
 * This runtime exception is typically used for wrapping exceptions thrown during the JVM operation. The
 * {@link #getCause()} method returns the wrapped original cause (if any).
 *
 * @author sunqian
 */
public class JvmException extends FjRuntimeException {

    /**
     * Empty constructor.
     */
    public JvmException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public JvmException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public JvmException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public JvmException(@Nullable Throwable cause) {
        super(cause);
    }
}
