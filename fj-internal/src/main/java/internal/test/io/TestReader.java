package internal.test.io;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.Reader;

/**
 * A scriptable {@link Reader} for tests. A test arms the behavior of the next operations with
 * {@link #nextOp(NextOp)}; {@link #ready()} and {@link #markSupported()} delegate to the wrapped reader.
 *
 * @author sunqian
 */
public class TestReader extends Reader {

    private final @Nonnull Reader in;
    private final @Nonnull NextOps nextOps = new NextOps();
    private boolean marked;
    private boolean closed;

    /**
     * Constructs a reader wrapping the given reader.
     *
     * @param in the given reader
     */
    public TestReader(@Nonnull Reader in) {
        this.in = in;
    }

    /**
     * Arms the given behavior for the next matching operation. This method is equivalent to:
     * <pre>{@code
     * nextOp(op, 1);
     * }</pre>
     *
     * @param op the behavior to arm
     * @return this reader itself
     * @see #nextOp(NextOp, int)
     */
    public @Nonnull TestReader nextOp(@Nonnull NextOp op) {
        return nextOp(op, 1);
    }

    /**
     * Arms the given behavior for the next specified number of matching operations. The behavior expires after that
     * number of operations, or never if it is {@link NextOp#ALWAYS}.
     *
     * @param op    the behavior to arm
     * @param times the number of matching operations, must be {@code > 0}
     * @return this reader itself
     * @throws IllegalArgumentException if {@code times <= 0}
     */
    public @Nonnull TestReader nextOp(@Nonnull NextOp op, int times) throws IllegalArgumentException {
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
        int c = in.read();
        return c;
    }

    @Override
    public int read(char @Nonnull [] b) throws IOException {
        return read(b, 0, b.length);
    }

    @Override
    public int read(char @Nonnull [] b, int off, int len) throws IOException {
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
        int count = in.read(b, off, len);
        return count;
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
        long count = in.skip(n);
        return count;
    }

    @Override
    public boolean ready() throws IOException {
        ensureOpen();
        NextOp op = nextOps.match(NextOp.Target.READY);
        if (op != null && op.kind() == NextOp.Kind.READY) {
            return op.value() != 0;
        }
        return in.ready();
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
    public synchronized void mark(int readlimit) throws IOException {
        ensureOpen();
        if (nextOps.match(NextOp.Target.MARK) != null) {
            throw new IOException();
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
            throw new IOException("Reader closed.");
        }
    }
}
