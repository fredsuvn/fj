package internal.test.io;

import space.sunqian.annotation.Nonnull;

/**
 * The behavior of the next operations of a test stream. A test installs a behavior with
 * {@link TestInputStream#nextOp(NextOp)}, {@link TestReader#nextOp(NextOp)}, {@link TestOutputStream#nextOp(NextOp)} or
 * {@link TestWriter#nextOp(NextOp)}, and the operation it targets behaves accordingly the next time it is called.
 * <p>
 * A behavior is armed for a number of matching operations: one by default, or {@link #ALWAYS} for a behavior that
 * lasts until it is replaced. The counter is per behavior and per targeted operation, so several behaviors can be
 * armed at the same time without interfering.
 *
 * @author sunqian
 */
public final class NextOp {

    /**
     * The number of operations that never expires.
     */
    public static final int ALWAYS = Integer.MAX_VALUE;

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

    private NextOp(@Nonnull Kind kind, int value) {
        this.kind = kind;
        this.value = value;
    }

    /**
     * Returns the behavior that returns everything to normal and clears the armed behaviors.
     *
     * @return the normal behavior
     */
    public static @Nonnull NextOp normal() {
        return new NextOp(Kind.NORMAL, 0);
    }

    /**
     * Returns the behavior that throws an {@link java.io.IOException} for every operation.
     * {@link java.io.InputStream#markSupported()} cannot throw and is not affected, and
     * {@link java.io.InputStream#mark(int)}, which declares no checked exception, throws the unchecked
     * {@link TestIOException}.
     *
     * @return the behavior that throws
     */
    public static @Nonnull NextOp ioException() {
        return new NextOp(Kind.IO_EXCEPTION, 0);
    }

    /**
     * Returns the behavior that makes a read return zero bytes.
     *
     * @return the behavior of a zero-byte read
     */
    public static @Nonnull NextOp readZero() {
        return new NextOp(Kind.READ_ZERO, 0);
    }

    /**
     * Returns the behavior that makes a read reach the end of the data.
     *
     * @return the behavior of the end of the data
     */
    public static @Nonnull NextOp reachEnd() {
        return new NextOp(Kind.REACH_END, 0);
    }

    /**
     * Returns the behavior that makes {@link java.io.InputStream#available()} return the given value.
     *
     * @param value the value to return
     * @return the behavior of a given available value
     */
    public static @Nonnull NextOp available(int value) {
        return new NextOp(Kind.AVAILABLE, value);
    }

    /**
     * Returns the behavior that makes {@link java.io.Reader#ready()} return the given value.
     *
     * @param value the value to return
     * @return the behavior of a given ready value
     */
    public static @Nonnull NextOp ready(boolean value) {
        return new NextOp(Kind.READY, value ? 1 : 0);
    }

    /**
     * Returns the behavior that makes {@link java.io.InputStream#markSupported()} return the given value.
     *
     * @param value the value to return
     * @return the behavior of a given mark-supported value
     */
    public static @Nonnull NextOp markSupported(boolean value) {
        return new NextOp(Kind.MARK_SUPPORTED, value ? 1 : 0);
    }

    /**
     * Returns the behavior that makes {@link java.io.Reader#reset()} throw when no mark has been set.
     *
     * @return the behavior of a reset without mark
     */
    public static @Nonnull NextOp resetWithoutMarkThrows() {
        return new NextOp(Kind.RESET_WITHOUT_MARK_THROWS, 0);
    }

    /**
     * Returns the behavior that makes {@link java.io.Closeable#close()} close the stream: every subsequent operation
     * that declares an {@link java.io.IOException} throws, while {@link java.io.InputStream#markSupported()} still
     * delegates to the wrapped stream.
     *
     * @return the behavior of a closeable stream
     */
    public static @Nonnull NextOp closeable() {
        return new NextOp(Kind.CLOSEABLE, 0);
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
