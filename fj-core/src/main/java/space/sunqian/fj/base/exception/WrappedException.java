package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nonnull;

/**
 * A runtime exception that wraps a throwable; the original throwable is available from {@link #getCause()}.
 * <p>
 * It is used when a caller needs to report a failure as an unchecked exception while keeping the original cause.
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
