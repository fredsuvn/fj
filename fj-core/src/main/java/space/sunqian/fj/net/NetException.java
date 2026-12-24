package space.sunqian.fj.net;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.io.IORuntimeException;

import java.io.IOException;
import java.io.InterruptedIOException;

/**
 * Exception for network operations.
 * <p>
 * The {@link #reason()} classifies the failure; it is derived from the direct cause when no reason is given
 * explicitly.
 *
 * @author sunqian
 */
public class NetException extends IORuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * The reason why a network operation failed.
     *
     * @author sunqian
     */
    public enum Reason {

        /**
         * An I/O error occurred.
         */
        IO,

        /**
         * An argument is invalid.
         */
        INVALID_ARGUMENT,

        /**
         * A timeout is invalid.
         */
        INVALID_TIMEOUT,

        /**
         * The operation is not supported by the sender, such as broadcast on a non-broadcast sender.
         */
        UNSUPPORTED_BROADCAST,

        /**
         * The thread was interrupted during the operation.
         */
        INTERRUPTED,

        /**
         * The failure has another cause, or no cause is available.
         */
        OTHER
    }

    private final @Nonnull Reason reason;

    /**
     * Empty constructor.
     */
    public NetException() {
        super();
        this.reason = Reason.OTHER;
    }

    /**
     * Constructs with the message.
     *
     * @param message the message
     */
    public NetException(@Nullable String message) {
        super(message);
        this.reason = Reason.OTHER;
    }

    /**
     * Constructs with the message and cause.
     *
     * @param message the message
     * @param cause   the cause
     */
    public NetException(@Nullable String message, @Nullable Throwable cause) {
        super(message, cause);
        this.reason = reasonOf(cause);
    }

    /**
     * Constructs with the cause.
     *
     * @param cause the cause
     */
    public NetException(@Nullable Throwable cause) {
        super(cause);
        this.reason = reasonOf(cause);
    }

    /**
     * Constructs with the given reason.
     *
     * @param reason the reason why the network operation failed
     */
    public NetException(@Nonnull Reason reason) {
        super();
        this.reason = reason;
    }

    /**
     * Constructs with the given reason and cause.
     *
     * @param reason the reason why the network operation failed
     * @param cause  the original exception, or {@code null} when there is no cause
     */
    public NetException(@Nonnull Reason reason, @Nullable Throwable cause) {
        super(cause);
        this.reason = reason;
    }

    /**
     * Constructs with the given reason and message.
     *
     * @param reason  the reason why the network operation failed
     * @param message the message
     */
    public NetException(@Nonnull Reason reason, @Nullable String message) {
        super(message);
        this.reason = reason;
    }

    /**
     * Returns the reason why the network operation failed.
     *
     * @return the failure reason
     */
    public @Nonnull Reason reason() {
        return reason;
    }

    /**
     * Returns whether this exception has the given reason.
     *
     * @param reason the reason to check
     * @return whether this exception has the given reason
     */
    public boolean hasReason(@Nonnull Reason reason) {
        return this.reason == reason;
    }

    private static @Nonnull Reason reasonOf(@Nullable Throwable cause) {
        if (cause instanceof NetException) {
            return ((NetException) cause).reason();
        }
        if (cause instanceof InterruptedException || cause instanceof InterruptedIOException) {
            return Reason.INTERRUPTED;
        }
        if (cause instanceof IllegalArgumentException) {
            return Reason.INVALID_ARGUMENT;
        }
        if (cause instanceof IOException) {
            return Reason.IO;
        }
        return Reason.OTHER;
    }
}
