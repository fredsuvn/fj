package internal.test.io;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.InputStream;

/**
 * A scriptable {@link InputStream} for tests. A test arms the behavior of the next operations with
 * {@link #nextOp(NextOp)}; {@link #available()} and {@link #markSupported()} delegate to the wrapped stream.
 *
 * @author sunqian
 */
public class TestInputStream extends InputStream {

    private final @Nonnull InputStream in;
    private final @Nonnull NextOps nextOps = new NextOps();
    private boolean marked;
    private boolean closed;

    /**
     * Constructs a stream wrapping the given stream.
     *
     * @param in the given stream
     */
    public TestInputStream(@Nonnull InputStream in) {
        this.in = in;
    }

    /**
     * Arms the given behavior for the next matching operation. This method is equivalent to:
     * <pre>{@code
     * nextOp(op, 1);
     * }</pre>
     *
     * @param op the behavior to arm
     * @return this stream itself
     * @see #nextOp(NextOp, int)
     */
    public @Nonnull TestInputStream nextOp(@Nonnull NextOp op) {
        return nextOp(op, 1);
    }

    /**
     * Arms the given behavior for the next specified number of matching operations. The behavior expires after that
     * number of operations, or never if it is {@link NextOp#ALWAYS}.
     *
     * @param op    the behavior to arm
     * @param times the number of matching operations, must be {@code > 0}
     * @return this stream itself
     * @throws IllegalArgumentException if {@code times <= 0}
     */
    public @Nonnull TestInputStream nextOp(@Nonnull NextOp op, int times) throws IllegalArgumentException {
        nextOps.set(op, times);
        return this;
    }

    @Override
    public int read() throws IOException {
        ensureOpen();
        NextOp op = nextOps.match(NextOp.Target.READ);
        if (op != null) {
            switch (op.kind()) {
                case IO_EXCEPTION:
                    throw new IOException();
                case READ_ZERO:
                case REACH_END:
                    return -1;
                default:
                    break;
            }
        }
        return in.read();
    }

    @Override
    public int read(byte @Nonnull [] b) throws IOException {
        return read(b, 0, b.length);
    }

    @Override
    public int read(byte @Nonnull [] b, int off, int len) throws IOException {
        ensureOpen();
        NextOp op = nextOps.match(NextOp.Target.READ);
        if (op != null) {
            switch (op.kind()) {
                case IO_EXCEPTION:
                    throw new IOException();
                case READ_ZERO:
                    return 0;
                case REACH_END:
                    return -1;
                default:
                    break;
            }
        }
        return in.read(b, off, len);
    }

    @Override
    public long skip(long n) throws IOException {
        ensureOpen();
        NextOp op = nextOps.match(NextOp.Target.SKIP);
        if (op != null) {
            switch (op.kind()) {
                case IO_EXCEPTION:
                    throw new IOException();
                case READ_ZERO:
                case REACH_END:
                    return 0;
                default:
                    break;
            }
        }
        return in.skip(n);
    }

    @Override
    public int available() throws IOException {
        ensureOpen();
        NextOp op = nextOps.match(NextOp.Target.AVAILABLE);
        if (op != null) {
            switch (op.kind()) {
                case IO_EXCEPTION:
                    throw new IOException();
                case AVAILABLE:
                    return op.value();
                case READ_ZERO:
                case REACH_END:
                    return 0;
                default:
                    break;
            }
        }
        return in.available();
    }

    @Override
    public boolean markSupported() {
        NextOp op = nextOps.match(NextOp.Target.MARK_SUPPORTED);
        if (op != null && op.kind() == NextOp.Kind.MARK_SUPPORTED) {
            return op.value() != 0;
        }
        return in.markSupported();
    }

    @Override
    public synchronized void mark(int readlimit) {
        if (nextOps.match(NextOp.Target.MARK) != null) {
            throw new TestIOException();
        }
        marked = true;
        in.mark(readlimit);
    }

    @Override
    public synchronized void reset() throws IOException {
        ensureOpen();
        NextOp op = nextOps.match(NextOp.Target.RESET);
        if (op != null) {
            if (op.kind() == NextOp.Kind.IO_EXCEPTION) {
                throw new IOException();
            }
            if (op.kind() == NextOp.Kind.RESET_WITHOUT_MARK_THROWS && !marked) {
                throw new IOException("Mark not set.");
            }
        }
        in.reset();
        marked = false;
    }

    @Override
    public void close() throws IOException {
        NextOp op = nextOps.match(NextOp.Target.CLOSE);
        if (op != null) {
            if (op.kind() == NextOp.Kind.IO_EXCEPTION) {
                throw new IOException();
            }
            if (op.kind() == NextOp.Kind.CLOSEABLE) {
                closed = true;
                return;
            }
        }
        in.close();
    }

    private void ensureOpen() throws IOException {
        if (closed) {
            throw new IOException("Stream closed.");
        }
    }
}
