package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.ThreadSafe;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.Charset;

/**
 * Factory and shared helpers for {@link ByteIO} implementations.
 */
final class ByteIOBack {

    static @Nonnull ByteIO defaultIO() {
        return DefaultIO.DEFAULT;
    }

    static @Nonnull ByteIO of(int bufferSize) throws IllegalArgumentException {
        IOChecker.checkBufSize(bufferSize);
        return bufferSize == DefaultIO.DEFAULT_BUFFER_SIZE ? DefaultIO.DEFAULT : new SizedByteIO(bufferSize);
    }

    @ThreadSafe
    private static final class SizedByteIO implements ByteIO {

        private final int bufferSize;

        private SizedByteIO(int bufferSize) {
            this.bufferSize = bufferSize;
        }

        @Override
        public int bufferSize() {
            return bufferSize;
        }
    }

    static void write(
        byte @Nonnull [] src, int off, int len, @Nonnull OutputStream dst
    ) throws IndexOutOfBoundsException, IORuntimeException {
        try {
            dst.write(src, off, len);
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    static void write(@Nonnull ByteBuffer src, @Nonnull OutputStream dst) throws IORuntimeException {
        BufferKit.readTo(src, dst);
    }

    static void write(@Nonnull ByteBuffer src, @Nonnull WritableByteChannel dst) throws IORuntimeException {
        BufferKit.readTo(src, dst);
    }

    static void write(
        @Nonnull String src, @Nonnull Charset charset, @Nonnull OutputStream dst
    ) throws IORuntimeException {
        byte[] bytes = src.getBytes(charset);
        write(bytes, 0, bytes.length, dst);
    }

    static void write(
        @Nonnull String src, @Nonnull Charset charset, @Nonnull WritableByteChannel dst
    ) throws IORuntimeException {
        write(ByteBuffer.wrap(src.getBytes(charset)), dst);
    }

    private ByteIOBack() {
    }
}
