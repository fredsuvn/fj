package internal.test.io.scripted;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

/**
 * A scriptable {@link Writer} for tests. A test arms the behavior of the next operations with
 * {@link #nextOp(ScriptedOp)}, and the written characters are available from {@link #toString()}.
 *
 * @author sunqian
 */
public class ScriptedWriter extends Writer {

    private final @Nonnull StringWriter out = new StringWriter();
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
     * @return this writer itself
     * @see #nextOp(ScriptedOp, int)
     */
    public @Nonnull ScriptedWriter nextOp(@Nonnull ScriptedOp op) {
        return nextOp(op, 1);
    }

    /**
     * Arms the given behavior for the next specified number of matching operations. The behavior expires after that
     * number of operations, or never if it is {@link ScriptedOp#ALWAYS}. Behaviors do not interfere with each other:
     * each applies only to the operations it targets and keeps its own count.
     *
     * @param op    the behavior to arm
     * @param times the number of matching operations, must be {@code > 0}
     * @return this writer itself
     * @throws IllegalArgumentException if {@code times <= 0}
     */
    public @Nonnull ScriptedWriter nextOp(@Nonnull ScriptedOp op, int times) throws IllegalArgumentException {
        scriptedOps.set(op, times);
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
        checkWritable(ScriptedOp.Target.WRITE);
        out.write(c);
    }

    @Override
    public void write(char @Nonnull [] cbuf, int off, int len) throws IOException {
        checkWritable(ScriptedOp.Target.WRITE);
        out.write(cbuf, off, len);
    }

    @Override
    public void write(@Nonnull String str, int off, int len) throws IOException {
        checkWritable(ScriptedOp.Target.WRITE);
        out.write(str, off, len);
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
                throw new IOException("Scripted Writer throws.");
            }
            closed = true;
            return;
        }
        out.close();
    }

    private void checkWritable(@Nonnull ScriptedOp.Target target) throws IOException {
        if (scriptedOps.match(target) != null) {
            throw new IOException("Scripted Writer throws.");
        }
        if (closed) {
            throw new IOException("Scripted Writer closed.");
        }
    }
}
