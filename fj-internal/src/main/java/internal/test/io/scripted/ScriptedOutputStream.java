package internal.test.io.scripted;

import space.sunqian.annotation.Nonnull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * A scriptable {@link OutputStream} for tests. A test arms the behavior of the next operations with
 * {@link #nextOp(ScriptedOp)}, and the written bytes are available from {@link #toByteArray()}.
 *
 * @author sunqian
 */
public class ScriptedOutputStream extends OutputStream {

    private final @Nonnull ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final @Nonnull ScriptedOps scriptedOps = new ScriptedOps();
    private boolean closed;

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
    public @Nonnull ScriptedOutputStream nextOp(@Nonnull ScriptedOp op) {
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
    public @Nonnull ScriptedOutputStream nextOp(@Nonnull ScriptedOp op, int times) throws IllegalArgumentException {
        scriptedOps.set(op, times);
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
        checkWritable(ScriptedOp.Target.WRITE);
        out.write(b);
    }

    @Override
    public void write(byte @Nonnull [] b, int off, int len) throws IOException {
        checkWritable(ScriptedOp.Target.WRITE);
        out.write(b, off, len);
    }

    @Override
    public void flush() throws IOException {
        checkWritable(ScriptedOp.Target.FLUSH);
        out.flush();
    }

    @Override
    public void close() throws IOException {
        ScriptedOp op = scriptedOps.match(ScriptedOp.Target.CLOSE);
        if (op != null) {
            if (op.kind() == ScriptedOp.Kind.IO_EXCEPTION) {
                throw new IOException("Scripted Output Stream throws.");
            }
            closed = true;
            return;
        }
        out.close();
    }

    private void checkWritable(@Nonnull ScriptedOp.Target target) throws IOException {
        if (scriptedOps.match(target) != null) {
            throw new IOException("Scripted Output Stream throws.");
        }
        if (closed) {
            throw new IOException("Scripted Output Stream closed.");
        }
    }
}
