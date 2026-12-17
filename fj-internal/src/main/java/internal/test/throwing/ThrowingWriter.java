package internal.test.throwing;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.Writer;

/**
 * A writer of which all methods throw the {@link IOException}.
 *
 * @author sunqian
 */
public class ThrowingWriter extends Writer {

    @Override
    public void write(int c) throws IOException {
        throw new IOException();
    }

    @Override
    public void write(char @Nonnull [] cbuf) throws IOException {
        throw new IOException();
    }

    @Override
    public void write(char @Nonnull [] cbuf, int off, int len) throws IOException {
        throw new IOException();
    }

    @Override
    public void write(@Nonnull String str) throws IOException {
        throw new IOException();
    }

    @Override
    public void write(@Nonnull String str, int off, int len) throws IOException {
        throw new IOException();
    }

    @Override
    public void flush() throws IOException {
        throw new IOException();
    }

    @Override
    public void close() throws IOException {
        throw new IOException();
    }
}
