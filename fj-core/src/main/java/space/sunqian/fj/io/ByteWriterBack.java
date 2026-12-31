package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;

final class ByteWriterBack {

    private ByteWriterBack() {
    }

    static @Nonnull ByteWriter from(@Nonnull @RetainedParam OutputStream dst) {
        return new OutputStreamByteWriter(dst);
    }

    static @Nonnull ByteWriter from(@Nonnull @RetainedParam WritableByteChannel dst) {
        return new ChannelByteWriter(dst);
    }

    static @Nonnull ByteWriter from(@Nonnull @RetainedParam ByteBuffer dst) {
        return new BufferByteWriter(dst);
    }

    static @Nonnull ByteWriter from(
        byte @Nonnull @RetainedParam [] dst, int off, int len
    ) throws IndexOutOfBoundsException {
        IOChecker.checkOffLen(off, len, dst.length);
        return new ArrayByteWriter(dst, off, len);
    }

    static @Nonnull ByteWriter limited(
        @Nonnull @RetainedParam ByteWriter writer, long limit
    ) throws IllegalArgumentException {
        IOChecker.checkLimit(limit);
        return new LimitedByteWriter(writer, limit);
    }

    static @Nonnull OutputStream asOutputStream(@Nonnull @RetainedParam ByteWriter writer) {
        return new AsOutputStream(writer);
    }

    private static final class OutputStreamByteWriter implements ByteWriter {

        private final @Nonnull OutputStream dst;

        private OutputStreamByteWriter(@Nonnull @RetainedParam OutputStream dst) {
            this.dst = dst;
        }

        @Override
        public void write(byte data) throws IORuntimeException {
            try {
                dst.write(data & 0xFF);
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void write(byte @Nonnull [] src, int off, int len)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkOffLen(off, len, src.length);
            if (len == 0) {
                return;
            }
            try {
                dst.write(src, off, len);
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void write(@Nonnull ByteBuffer src) throws IORuntimeException {
            if (!src.hasRemaining()) {
                return;
            }
            BufferKit.readTo(src, dst);
        }

        @Override
        public void flush() throws IORuntimeException {
            try {
                dst.flush();
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void close() throws IORuntimeException {
            try {
                dst.close();
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }
    }

    private static final class ChannelByteWriter implements ByteWriter {

        private final @Nonnull WritableByteChannel dst;
        private final byte @Nonnull [] one = new byte[1];

        private ChannelByteWriter(@Nonnull @RetainedParam WritableByteChannel dst) {
            this.dst = dst;
        }

        @Override
        public void write(byte data) throws IORuntimeException {
            one[0] = data;
            write(one, 0, 1);
        }

        @Override
        public void write(byte @Nonnull [] src, int off, int len)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkOffLen(off, len, src.length);
            if (len == 0) {
                return;
            }
            BufferKit.readTo(ByteBuffer.wrap(src, off, len), dst);
        }

        @Override
        public void write(@Nonnull ByteBuffer src) throws IORuntimeException {
            if (!src.hasRemaining()) {
                return;
            }
            BufferKit.readTo(src, dst);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() throws IORuntimeException {
            try {
                dst.close();
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }
    }

    private static final class BufferByteWriter implements ByteWriter {

        private final @Nonnull ByteBuffer dst;

        private BufferByteWriter(@Nonnull @RetainedParam ByteBuffer dst) {
            this.dst = dst;
        }

        @Override
        public void write(byte data) throws IORuntimeException {
            try {
                dst.put(data);
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void write(byte @Nonnull [] src, int off, int len)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkOffLen(off, len, src.length);
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(dst.remaining(), len);
            try {
                dst.put(src, off, len);
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void write(@Nonnull ByteBuffer src) throws IORuntimeException {
            int len = src.remaining();
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(dst.remaining(), len);
            try {
                dst.put(src);
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    private static final class ArrayByteWriter implements ByteWriter {

        private final byte @Nonnull [] dst;
        private final int end;
        private int pos;

        private ArrayByteWriter(byte @Nonnull @RetainedParam [] dst, int off, int len) {
            this.dst = dst;
            this.pos = off;
            this.end = off + len;
        }

        @Override
        public void write(byte data) throws IORuntimeException {
            IOChecker.checkRemaining(end - pos, 1);
            dst[pos++] = data;
        }

        @Override
        public void write(byte @Nonnull [] src, int off, int len)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkOffLen(off, len, src.length);
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(end - pos, len);
            System.arraycopy(src, off, dst, pos, len);
            pos += len;
        }

        @Override
        public void write(@Nonnull ByteBuffer src) throws IORuntimeException {
            int len = src.remaining();
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(end - pos, len);
            src.get(dst, pos, len);
            pos += len;
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    private static final class LimitedByteWriter implements ByteWriter {

        private final @Nonnull ByteWriter delegate;
        private final long limit;
        private long pos;

        private LimitedByteWriter(@Nonnull @RetainedParam ByteWriter delegate, long limit) {
            this.delegate = delegate;
            this.limit = limit;
        }

        @Override
        public void write(byte data) throws IORuntimeException {
            IOChecker.checkRemaining(limit - pos, 1);
            delegate.write(data);
            pos++;
        }

        @Override
        public void write(byte @Nonnull [] src, int off, int len)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkOffLen(off, len, src.length);
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(limit - pos, len);
            delegate.write(src, off, len);
            pos += len;
        }

        @Override
        public void write(@Nonnull ByteBuffer src) throws IORuntimeException {
            int len = src.remaining();
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(limit - pos, len);
            delegate.write(src);
            pos += len;
        }

        @Override
        public void flush() throws IORuntimeException {
            delegate.flush();
        }

        @Override
        public void close() throws IORuntimeException {
            delegate.close();
        }
    }

    private static final class AsOutputStream extends AbstractOutputStream {

        private final @Nonnull ByteWriter writer;

        private AsOutputStream(@Nonnull @RetainedParam ByteWriter writer) {
            this.writer = writer;
        }

        @Override
        public void write(int b) throws IOException {
            try {
                writer.write((byte) b);
            } catch (IORuntimeException e) {
                throw new IOException(e);
            }
        }

        @Override
        protected void doWrite(byte @Nonnull [] b, int off, int len) throws IOException {
            try {
                writer.write(b, off, len);
            } catch (IORuntimeException e) {
                throw new IOException(e);
            }
        }

        @Override
        public void flush() throws IOException {
            try {
                writer.flush();
            } catch (IORuntimeException e) {
                throw new IOException(e);
            }
        }

        @Override
        public void close() throws IOException {
            try {
                writer.close();
            } catch (IORuntimeException e) {
                throw new IOException(e);
            }
        }
    }
}
