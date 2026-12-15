package space.sunqian.fj.utils.codec;

import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.FjRuntimeException;

/**
 * Exception for encoding/decoding. The {@link #position()} returns the position where this exception occurs.
 *
 * @author sunqian
 */
public class CodecException extends FjRuntimeException {

    private final long position;

    /**
     * Empty constructor.
     */
    public CodecException() {
        super();
        this.position = -1;
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public CodecException(@Nullable String message) {
        super(message);
        this.position = -1;
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public CodecException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
        this.position = -1;
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public CodecException(@Nullable Throwable cause) {
        super(cause);
        this.position = -1;
    }

    /**
     * Empty with the position.
     *
     * @param position the position where this exception occurs
     */
    public CodecException(long position) {
        super();
        this.position = position;
    }

    /**
     * Constructs with the position and message.
     *
     * @param position the position where this exception occurs
     * @param message  the message
     */
    public CodecException(long position, @Nullable String message) {
        super(message);
        this.position = position;
    }

    /**
     * Constructs with the position, message and cause.
     *
     * @param position the position where this exception occurs
     * @param message  the message
     * @param cause    the cause
     */
    public CodecException(long position, @Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
        this.position = position;
    }

    /**
     * Constructs with the position and cause.
     *
     * @param position the position where this exception occurs
     * @param cause    the cause
     */
    public CodecException(long position, @Nullable Throwable cause) {
        super(cause);
        this.position = position;
    }

    /**
     * Returns the position where this exception occurs, may be {@code -1} if the position is unknown.
     *
     * @return the position where this exception occurs, may be {@code -1} if the position is unknown
     */
    public long position() {
        return position;
    }
}
