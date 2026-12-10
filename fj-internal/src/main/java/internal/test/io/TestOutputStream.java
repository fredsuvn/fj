package internal.test.io;

import space.sunqian.annotation.Nonnull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * A scriptable {@link OutputStream} for tests. A test arms the behavior of the next operations with
 * {@link #nextOp(NextOp)}, and the written bytes are available from {@link #toByteArray()}.
 *
 * @author sunqian
 */
public class TestOutputStream extends OutputStream {

    private final @Nonnull ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final @Nonnull NextOps nextOps = new NextOps();
    private boolean closed;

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
    public @Nonnull TestOutputStream nextOp(@Nonnull NextOp op) {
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
    public @Nonnull TestOutputStream nextOp(@Nonnull NextOp op, int times) throws IllegalArgumentException {
        nextOps.set(op, times);
        return this;
    }

    /**
     * Returns a copy of the bytes written so far.
     *
     * @return a copy of the bytes written so far
     */
    public byte @Nonnull [] toByteArray() {
        return out.toByteArray();
    }

    @Override
    public void write(int b) throws IOException {
        checkWritable(NextOp.Target.WRITE);
        out.write(b);
    }

    @Override
    public void write(byte @Nonnull [] b, int off, int len) throws IOException {
        checkWritable(NextOp.Target.WRITE);
        out.write(b, off, len);
    }

    @Override
    public void flush() throws IOException {
        checkWritable(NextOp.Target.FLUSH);
        out.flush();
    }

    @Override
    public void close() throws IOException {
        NextOp op = nextOps.match(NextOp.Target.CLOSE);
        if (op != null) {
            if (op.kind() == NextOp.Kind.IO_EXCEPTION) {
                throw new IOException("Stream throws.");
            }
            if (op.kind() == NextOp.Kind.CLOSEABLE) {
                closed = true;
                return;
            }
        }
        out.close();
    }

    private void checkWritable(@Nonnull NextOp.Target target) throws IOException {
        NextOp op = nextOps.match(target);
        if (op != null && op.kind() == NextOp.Kind.IO_EXCEPTION) {
            throw new IOException("Stream throws.");
        }
        if (closed) {
            throw new IOException("Stream closed.");
        }
    }
}
