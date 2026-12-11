package internal.test.io.scripted;

import internal.test.io.IOTestingException;
import space.sunqian.annotation.Nonnull;

/**
 * The behavior of the next operations of a test double. A test installs a behavior with
 * {@link ScriptedInputStream#nextOp(ScriptedOp)}, {@link ScriptedReader#nextOp(ScriptedOp)},
 * {@link ScriptedOutputStream#nextOp(ScriptedOp)} or {@link ScriptedWriter#nextOp(ScriptedOp)}, and the operation it
 * targets behaves accordingly the next time it is called.
 * <p>
 * A behavior is armed for a number of matching operations: one by default, or {@link #ALWAYS} for a behavior that lasts
 * until it is replaced. The counter is per behavior and per targeted operation, so several behaviors can be armed at
 * the same time without interfering.
 * <p>
 * Instances are immutable and may be shared; the value-less behaviors are returned as constants.
 *
 * @author sunqian
 */
public final class ScriptedOp {

    /**
     * The number of operations that never expires.
     */
    public static final int ALWAYS = Integer.MAX_VALUE;

    static final @Nonnull ScriptedOp NORMAL = new ScriptedOp(Kind.NORMAL, 0);
    private static final @Nonnull ScriptedOp IO_EXCEPTION = new ScriptedOp(Kind.IO_EXCEPTION, 0);
    private static final @Nonnull ScriptedOp READ_ZERO = new ScriptedOp(Kind.READ_ZERO, 0);
    private static final @Nonnull ScriptedOp REACH_END = new ScriptedOp(Kind.REACH_END, 0);
    private static final @Nonnull ScriptedOp READY_TRUE = new ScriptedOp(Kind.READY, 1);
    private static final @Nonnull ScriptedOp READY_FALSE = new ScriptedOp(Kind.READY, 0);
    private static final @Nonnull ScriptedOp MARK_SUPPORTED_TRUE = new ScriptedOp(Kind.MARK_SUPPORTED, 1);
    private static final @Nonnull ScriptedOp MARK_SUPPORTED_FALSE = new ScriptedOp(Kind.MARK_SUPPORTED, 0);
    private static final @Nonnull ScriptedOp RESET_WITHOUT_MARK_THROWS =
        new ScriptedOp(Kind.RESET_WITHOUT_MARK_THROWS, 0);
    private static final @Nonnull ScriptedOp CLOSEABLE = new ScriptedOp(Kind.CLOSEABLE, 0);

    /**
     * The operation a behavior targets.
     */
    enum Target {
        READ,
        SKIP,
        AVAILABLE,
        READY,
        MARK,
        MARK_SUPPORTED,
        RESET,
        CLOSE,
        WRITE,
        FLUSH,
    }

    /**
     * The kind of a behavior.
     */
    enum Kind {
        NORMAL,
        IO_EXCEPTION,
        READ_ZERO,
        REACH_END,
        AVAILABLE,
        READY,
        MARK_SUPPORTED,
        RESET_WITHOUT_MARK_THROWS,
        CLOSEABLE,
    }

    private final @Nonnull Kind kind;
    private final int value;

    private ScriptedOp(@Nonnull Kind kind, int value) {
        this.kind = kind;
        this.value = value;
    }

    /**
     * Returns the behavior that returns everything to normal and clears the armed behaviors.
     *
     * @return the normal behavior
     */
    public static @Nonnull ScriptedOp normal() {
        return NORMAL;
    }

    /**
     * Returns the behavior that throws an {@link java.io.IOException} for every operation.
     * {@link java.io.InputStream#markSupported()} cannot throw and is not affected, and
     * {@link java.io.InputStream#mark(int)}, which declares no checked exception, throws the unchecked
     * {@link IOTestingException}.
     *
     * @return the behavior that throws
     */
    public static @Nonnull ScriptedOp ioException() {
        return IO_EXCEPTION;
    }

    /**
     * Returns the behavior that makes a read return zero bytes.
     *
     * @return the behavior of a zero-byte read
     */
    public static @Nonnull ScriptedOp readZero() {
        return READ_ZERO;
    }

    /**
     * Returns the behavior that makes a read reach the end of the data.
     *
     * @return the behavior of the end of the data
     */
    public static @Nonnull ScriptedOp reachEnd() {
        return REACH_END;
    }

    /**
     * Returns the behavior that makes {@link java.io.InputStream#available()} return the given value.
     *
     * @param value the value to return
     * @return the behavior of a given available value
     */
    public static @Nonnull ScriptedOp available(int value) {
        return new ScriptedOp(Kind.AVAILABLE, value);
    }

    /**
     * Returns the behavior that makes {@link java.io.Reader#ready()} return the given value.
     *
     * @param value the value to return
     * @return the behavior of a given ready value
     */
    public static @Nonnull ScriptedOp ready(boolean value) {
        return value ? READY_TRUE : READY_FALSE;
    }

    /**
     * Returns the behavior that makes {@link java.io.InputStream#markSupported()} return the given value.
     *
     * @param value the value to return
     * @return the behavior of a given mark-supported value
     */
    public static @Nonnull ScriptedOp markSupported(boolean value) {
        return value ? MARK_SUPPORTED_TRUE : MARK_SUPPORTED_FALSE;
    }

    /**
     * Returns the behavior that makes {@link java.io.Reader#reset()} throw when no mark has been set.
     *
     * @return the behavior of a reset without mark
     */
    public static @Nonnull ScriptedOp resetWithoutMarkThrows() {
        return RESET_WITHOUT_MARK_THROWS;
    }

    /**
     * Returns the behavior that makes {@link java.io.Closeable#close()} close the stream: every subsequent operation
     * that declares an {@link java.io.IOException} throws, while {@link java.io.InputStream#markSupported()} still
     * delegates to the wrapped stream.
     *
     * @return the behavior of a closeable stream
     */
    public static @Nonnull ScriptedOp closeable() {
        return CLOSEABLE;
    }

    boolean matches(@Nonnull Target target) {
        switch (kind) {
            case IO_EXCEPTION:
                return target != Target.MARK_SUPPORTED;
            case READ_ZERO:
            case REACH_END:
                return target == Target.READ || target == Target.SKIP || target == Target.AVAILABLE;
            case AVAILABLE:
                return target == Target.AVAILABLE;
            case READY:
                return target == Target.READY;
            case MARK_SUPPORTED:
                return target == Target.MARK_SUPPORTED;
            case RESET_WITHOUT_MARK_THROWS:
                return target == Target.RESET;
            case CLOSEABLE:
                return target == Target.CLOSE;
            default:
                return false;
        }
    }

    @Nonnull
    Kind kind() {
        return kind;
    }

    int value() {
        return value;
    }

    boolean isNormal() {
        return kind == Kind.NORMAL;
    }
}
