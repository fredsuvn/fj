package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;

import java.io.IOException;
import java.io.Writer;
import java.nio.CharBuffer;

final class CharWriterBack {

    private CharWriterBack() {
    }

    static @Nonnull CharWriter from(@Nonnull @RetainedParam Writer dst) {
        return new WriterCharWriter(dst);
    }

    static @Nonnull CharWriter from(@Nonnull @RetainedParam Appendable dst) {
        return new AppendableCharWriter(dst);
    }

    static @Nonnull CharWriter from(@Nonnull @RetainedParam CharBuffer dst) {
        return new BufferCharWriter(dst);
    }

    static @Nonnull CharWriter from(
        char @Nonnull @RetainedParam [] dst, int off, int len
    ) throws IndexOutOfBoundsException {
        IOChecker.checkOffLen(off, len, dst.length);
        return new ArrayCharWriter(dst, off, len);
    }

    static @Nonnull CharWriter limited(
        @Nonnull @RetainedParam CharWriter writer, long limit
    ) throws IllegalArgumentException {
        IOChecker.checkLimit(limit);
        return new LimitedCharWriter(writer, limit);
    }

    static @Nonnull Writer asWriter(@Nonnull @RetainedParam CharWriter writer) {
        return new AsWriter(writer);
    }

    private static class AppendableCharWriter implements CharWriter {

        protected final @Nonnull Appendable dst;

        private AppendableCharWriter(@Nonnull @RetainedParam Appendable dst) {
            this.dst = dst;
        }

        @Override
        public void write(char data) throws IORuntimeException {
            try {
                dst.append(data);
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void write(char @Nonnull [] src, int off, int len)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkOffLen(off, len, src.length);
            if (len == 0) {
                return;
            }
            append(CharBuffer.wrap(src, off, len));
        }

        @Override
        public void write(@Nonnull CharSequence src, int start, int end)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkStartEnd(start, end, src.length());
            if (start == end) {
                return;
            }
            append(src, start, end);
        }

        @Override
        public void write(@Nonnull CharBuffer src) throws IORuntimeException {
            int len = src.remaining();
            if (len == 0) {
                return;
            }
            append(src);
            src.position(src.position() + len);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }

        private void append(@Nonnull CharSequence src) throws IORuntimeException {
            try {
                dst.append(src);
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }

        private void append(@Nonnull CharSequence src, int start, int end) throws IORuntimeException {
            try {
                dst.append(src, start, end);
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }
    }

    private static final class WriterCharWriter extends AppendableCharWriter {

        private final @Nonnull Writer writer;

        private WriterCharWriter(@Nonnull @RetainedParam Writer dst) {
            super(dst);
            this.writer = dst;
        }

        @Override
        public void flush() throws IORuntimeException {
            try {
                writer.flush();
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void close() throws IORuntimeException {
            try {
                writer.close();
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }
    }

    private static final class BufferCharWriter implements CharWriter {

        private final @Nonnull CharBuffer dst;

        private BufferCharWriter(@Nonnull @RetainedParam CharBuffer dst) {
            this.dst = dst;
        }

        @Override
        public void write(char data) throws IORuntimeException {
            try {
                dst.put(data);
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void write(char @Nonnull [] src, int off, int len)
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
        public void write(@Nonnull CharSequence src, int start, int end)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkStartEnd(start, end, src.length());
            int len = end - start;
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(dst.remaining(), len);
            try {
                dst.put(CharBuffer.wrap(src, start, end));
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void write(@Nonnull CharBuffer src) throws IORuntimeException {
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

    private static final class ArrayCharWriter implements CharWriter {

        private final char @Nonnull [] dst;
        private final int endPos;
        private int pos;

        private ArrayCharWriter(char @Nonnull @RetainedParam [] dst, int off, int len) {
            this.dst = dst;
            this.pos = off;
            this.endPos = off + len;
        }

        @Override
        public void write(char data) throws IORuntimeException {
            IOChecker.checkRemaining(endPos - pos, 1);
            dst[pos++] = data;
        }

        @Override
        public void write(char @Nonnull [] src, int off, int len)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkOffLen(off, len, src.length);
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(endPos - pos, len);
            System.arraycopy(src, off, dst, pos, len);
            pos += len;
        }

        @Override
        public void write(@Nonnull CharSequence src, int start, int end)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkStartEnd(start, end, src.length());
            int len = end - start;
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(endPos - pos, len);
            for (int i = start; i < end; i++) {
                dst[pos++] = src.charAt(i);
            }
        }

        @Override
        public void write(@Nonnull CharBuffer src) throws IORuntimeException {
            int len = src.remaining();
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(endPos - pos, len);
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

    private static final class LimitedCharWriter implements CharWriter {

        private final @Nonnull CharWriter delegate;
        private final long limit;
        private long pos;

        private LimitedCharWriter(@Nonnull @RetainedParam CharWriter delegate, long limit) {
            this.delegate = delegate;
            this.limit = limit;
        }

        @Override
        public void write(char data) throws IORuntimeException {
            IOChecker.checkRemaining(limit - pos, 1);
            delegate.write(data);
            pos++;
        }

        @Override
        public void write(char @Nonnull [] src, int off, int len)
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
        public void write(@Nonnull CharSequence src, int start, int end)
            throws IndexOutOfBoundsException, IORuntimeException {
            IOChecker.checkStartEnd(start, end, src.length());
            int len = end - start;
            if (len == 0) {
                return;
            }
            IOChecker.checkRemaining(limit - pos, len);
            delegate.write(src, start, end);
            pos += len;
        }

        @Override
        public void write(@Nonnull CharBuffer src) throws IORuntimeException {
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

    private static final class AsWriter extends AbstractWriter {

        private final @Nonnull CharWriter writer;

        private AsWriter(@Nonnull @RetainedParam CharWriter writer) {
            this.writer = writer;
        }

        @Override
        public void write(int c) throws IOException {
            try {
                writer.write((char) c);
            } catch (IORuntimeException e) {
                throw new IOException(e);
            }
        }

        @Override
        protected void doWrite(char @Nonnull [] cbuf, int off, int len) throws IOException {
            try {
                writer.write(cbuf, off, len);
            } catch (IORuntimeException e) {
                throw new IOException(e);
            }
        }

        @Override
        protected void doWrite(@Nonnull String str, int off, int len) throws IOException {
            try {
                writer.write(str, off, off + len);
            } catch (IORuntimeException e) {
                throw new IOException(e);
            }
        }

        @Override
        public @Nonnull Writer append(@Nullable CharSequence csq) throws IOException {
            if (csq == null) {
                write(Fj.NULL_STRING);
            } else {
                try {
                    writer.write(csq);
                } catch (IORuntimeException e) {
                    throw new IOException(e);
                }
            }
            return this;
        }

        @Override
        public @Nonnull Writer append(@Nullable CharSequence csq, int start, int end) throws IOException {
            CharSequence actual = csq == null ? Fj.NULL_STRING : csq;
            try {
                writer.write(actual, start, end);
            } catch (IORuntimeException e) {
                throw new IOException(e);
            }
            return this;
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
