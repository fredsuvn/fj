package space.sunqian.fj.net.http;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.net.NetException;

/**
 * Exception for HTTP network operations.
 *
 * @author sunqian
 */
public class HttpNetException extends NetException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Empty constructor.
     */
    public HttpNetException() {
        super();
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public HttpNetException(@Nullable String message) {
        super(message);
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public HttpNetException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public HttpNetException(@Nullable Throwable cause) {
        super(cause);
    }
}
