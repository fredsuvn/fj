package internal.test.io;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

/**
 * A scriptable {@link Writer} for tests. A test arms the behavior of the next operations with
 * {@link #nextOp(NextOp)}, and the written characters are available from {@link #toString()}.
 *
 * @author sunqian
 */
public class TestWriter extends Writer {

    private final @Nonnull StringWriter out = new StringWriter();
    private final @Nonnull NextOps nextOps = new NextOps();
    private boolean closed;

    /**
     * Arms the given behavior for the next matching operation. This method is equivalent to:
     * <pre>{@code
     * nextOp(op, 1);
     * }</pre>
     *
     * @param op the behavior to arm
     * @return this writer itself
     * @see #nextOp(NextOp, int)
     */
    public @Nonnull TestWriter nextOp(@Nonnull NextOp op) {
        return nextOp(op, 1);
    }

    /**
     * Arms the given behavior for the next specified number of matching operations. The behavior expires after that
     * number of operations, or never if it is {@link NextOp#ALWAYS}.
     *
     * @param op    the behavior to arm
     * @param times the number of matching operations, must be {@code > 0}
     * @return this writer itself
     * @throws IllegalArgumentException if {@code times <= 0}
     */
    public @Nonnull TestWriter nextOp(@Nonnull NextOp op, int times) throws IllegalArgumentException {
        nextOps.set(op, times);
        return this;
    }

    /**
     * Returns the characters written so far.
     *
     * @return the characters written so far
     */
    @Override
    public @Nonnull String toString() {
        return out.toString();
    }

    @Override
    public void write(int c) throws IOException {
        checkWritable(NextOp.Target.WRITE);
        out.write(c);
    }

    @Override
    public void write(char @Nonnull [] cbuf, int off, int len) throws IOException {
        checkWritable(NextOp.Target.WRITE);
        out.write(cbuf, off, len);
    }

    @Override
    public void write(@Nonnull String str, int off, int len) throws IOException {
        checkWritable(NextOp.Target.WRITE);
        out.write(str, off, len);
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
                throw new IOException("Writer throws.");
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
            throw new IOException("Writer throws.");
        }
        if (closed) {
            throw new IOException("Writer closed.");
        }
    }
}
