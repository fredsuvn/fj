package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nonnull;

/**
 * Thrown to wrap a non-runtime exception; the original exception is available from {@link #getCause()}.
 *
 * @author sunqian
 */
public class WrappedException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an exception with the given cause.
     *
     * @param cause the given cause
     */
    public WrappedException(@Nonnull Throwable cause) {
        super(cause);
    }
}
