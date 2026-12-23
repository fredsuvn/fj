package space.sunqian.fj.invoke;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.FjRuntimeException;

import java.lang.reflect.InvocationTargetException;

/**
 * This runtime exception is used for wrapping exceptions thrown during an invocation, such as an exception during the
 * execution of {@link Invocable#invoke(Object, Object...)}. The {@link #getCause()} method returns the wrapped original
 * cause (if any).
 *
 * @author sunqian
 */
public class InvocationException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public InvocationException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the original cause.
     *
     * @param cause the original cause
     */
    public InvocationException(@Nullable Throwable cause) {
        super(cause instanceof InvocationTargetException ? cause.getCause() : cause);
    }
}
