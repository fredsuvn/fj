package internal.test.io.scripted;

import internal.test.io.IOTestingException;
import space.sunqian.annotation.Nonnull;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * A scriptable {@link InputStream} for tests over the given bytes. A test arms the behavior of the next operations with
 * {@link #nextOp(ScriptedOp)}.
 *
 * @author sunqian
 */
public class ScriptedInputStream extends InputStream {

    private final @Nonnull InputStream in;
    private final @Nonnull ScriptedOps scriptedOps = new ScriptedOps();
    private int maxReadSize = Integer.MAX_VALUE;
    private boolean marked;
    private boolean closed;

    /**
     * Constructs a stream over the given bytes.
     *
     * @param data the given bytes
     */
    public ScriptedInputStream(byte @Nonnull [] data) {
        this.in = new ByteArrayInputStream(data);
    }

    /**
     * Sets the maximum number of bytes returned by one array read operation.
     * <p>
     * The default is unlimited. A value of {@code 1} makes the stream return at most one byte per array read, which
     * is useful for testing short-read handling.
     *
     * @param maxReadSize the maximum number of bytes to return, must be {@code > 0}
     * @return this stream itself
     * @throws IllegalArgumentException if {@code maxReadSize <= 0}
     */
    public @Nonnull ScriptedInputStream maxReadSize(int maxReadSize) throws IllegalArgumentException {
        if (maxReadSize <= 0) {
            throw new IllegalArgumentException("maxReadSize must be positive");
        }
        this.maxReadSize = maxReadSize;
        return this;
    }

    /**
     * Arms the given behavior for the next matching operation. Several behaviors may be armed at the same time: each
     * one applies only to the operations it targets and expires after its own count. This method is equivalent to:
     * <pre>{@code
     * nextOp(op, 1);
     * }</pre>
     *
     * @param op the behavior to arm
     * @return this stream itself
     * @see #nextOp(ScriptedOp, int)
     */
    public @Nonnull ScriptedInputStream nextOp(@Nonnull ScriptedOp op) {
        return nextOp(op, 1);
    }

    /**
     * Arms the given behavior for the next specified number of matching operations. The behavior expires after that
     * number of operations, or never if it is {@link ScriptedOp#ALWAYS}. Behaviors do not interfere with each other:
     * each applies only to the operations it targets and keeps its own count.
     *
     * @param op    the behavior to arm
     * @param times the number of matching operations, must be {@code > 0}
     * @return this stream itself
     * @throws IllegalArgumentException if {@code times <= 0}
     */
    public @Nonnull ScriptedInputStream nextOp(@Nonnull ScriptedOp op, int times) throws IllegalArgumentException {
        scriptedOps.set(op, times);
        return this;
    }

    @Override
    public int read() throws IOException {
        ensureOpen();
        ScriptedOp op = scriptedOps.match(ScriptedOp.Target.READ);
        if (op != null) {
            if (op.kind() == ScriptedOp.Kind.IO_EXCEPTION) {
                throw new IOException();
            }
            return -1;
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
        ScriptedOp op = scriptedOps.match(ScriptedOp.Target.READ);
        if (op != null) {
            if (op.kind() == ScriptedOp.Kind.IO_EXCEPTION) {
                throw new IOException();
            }
            return op.kind() == ScriptedOp.Kind.READ_ZERO ? 0 : -1;
        }
        return in.read(b, off, Math.min(len, maxReadSize));
    }

    @Override
    public long skip(long n) throws IOException {
        ensureOpen();
        ScriptedOp op = scriptedOps.match(ScriptedOp.Target.SKIP);
        if (op != null) {
            if (op.kind() == ScriptedOp.Kind.IO_EXCEPTION) {
                throw new IOException();
            }
            return 0;
        }
        return in.skip(n);
    }

    @Override
    public int available() throws IOException {
        ensureOpen();
        ScriptedOp op = scriptedOps.match(ScriptedOp.Target.AVAILABLE);
        if (op != null) {
            if (op.kind() == ScriptedOp.Kind.IO_EXCEPTION) {
                throw new IOException();
            }
            if (op.kind() == ScriptedOp.Kind.AVAILABLE) {
                return op.value();
            }
            return 0;
        }
        return in.available();
    }

    @Override
    public boolean markSupported() {
        ScriptedOp op = scriptedOps.match(ScriptedOp.Target.MARK_SUPPORTED);
        if (op != null) {
            return op.value() != 0;
        }
        return in.markSupported();
    }

    @Override
    public synchronized void mark(int readlimit) {
        if (scriptedOps.match(ScriptedOp.Target.MARK) != null) {
            throw new IOTestingException();
        }
        marked = true;
        in.mark(readlimit);
    }

    @Override
    public synchronized void reset() throws IOException {
        ensureOpen();
        ScriptedOp op = scriptedOps.match(ScriptedOp.Target.RESET);
        if (op != null) {
            if (op.kind() == ScriptedOp.Kind.IO_EXCEPTION) {
                throw new IOException();
            }
            if (!marked) {
                throw new IOException("Mark not set.");
            }
        }
        in.reset();
    }

    @Override
    public void close() throws IOException {
        ScriptedOp op = scriptedOps.match(ScriptedOp.Target.CLOSE);
        if (op != null) {
            if (op.kind() == ScriptedOp.Kind.IO_EXCEPTION) {
                throw new IOException();
            }
            closed = true;
            return;
        }
        in.close();
    }

    private void ensureOpen() throws IOException {
        if (closed) {
            throw new IOException("Scripted Input Stream closed.");
        }
    }
}
