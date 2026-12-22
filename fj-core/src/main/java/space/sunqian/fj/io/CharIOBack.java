package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.ThreadSafe;

import java.io.IOException;
import java.io.Writer;

/**
 * Factory and shared helpers for {@link CharIO} implementations.
 */
final class CharIOBack {

    static @Nonnull CharIO defaultIO() {
        return DefaultIO.DEFAULT;
    }

    static @Nonnull CharIO of(int bufferSize) throws IllegalArgumentException {
        IOChecker.checkBufSize(bufferSize);
        return bufferSize == DefaultIO.DEFAULT_BUFFER_SIZE ? DefaultIO.DEFAULT : new SizedCharIO(bufferSize);
    }

    @ThreadSafe
    private static final class SizedCharIO implements CharIO {

        private final int bufferSize;

        private SizedCharIO(int bufferSize) {
            this.bufferSize = bufferSize;
        }

        @Override
        public int bufferSize() {
            return bufferSize;
        }
    }

    static void write(
        char @Nonnull [] src, int off, int len, @Nonnull Appendable dst
    ) throws IndexOutOfBoundsException, IORuntimeException {
        try {
            dst.append(new String(src, off, len));
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    static void write(char @Nonnull [] src, int off, int len, @Nonnull Writer dst) throws IORuntimeException {
        try {
            dst.write(src, off, len);
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    static void write(@Nonnull String src, @Nonnull Appendable dst) throws IORuntimeException {
        try {
            dst.append(src);
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    static void write(@Nonnull String src, @Nonnull Writer dst) throws IORuntimeException {
        try {
            dst.write(src);
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    private CharIOBack() {
    }
}
