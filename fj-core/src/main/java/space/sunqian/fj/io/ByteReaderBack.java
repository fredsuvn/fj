package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.bytes.BytesKit;
import space.sunqian.fj.base.math.MathKit;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;

final class ByteReaderBack {

    static @Nonnull ByteReader from(@Nonnull InputStream src, int bufSize) throws IllegalArgumentException {
        IOChecker.checkBufSize(bufSize);
        return new ByteStreamReader(src, bufSize);
    }

    static @Nonnull ByteReader from(@Nonnull ReadableByteChannel src, int bufSize) throws IllegalArgumentException {
        IOChecker.checkBufSize(bufSize);
        return new ByteChannelReader(src, bufSize);
    }

    static @Nonnull ByteReader from(byte @Nonnull [] src, int off, int len) throws IndexOutOfBoundsException {
        IOChecker.checkOffLen(off, len, src.length);
        return new ByteArrayReader(src, off, len);
    }

    static @Nonnull ByteReader from(@Nonnull ByteBuffer src) {
        return new ByteBufferReader(src);
    }

    static @Nonnull ByteReader limited(@Nonnull ByteReader reader, long limit) throws IllegalArgumentException {
        IOChecker.checkLimit(limit);
        return new LimitedReader(reader, limit);
    }

    static @Nonnull ByteChunk newSeg(@Nonnull ByteBuffer data, boolean end) {
        return new ByteChunkImpl(data, end);
    }

    static @Nonnull ByteChunk emptySeg(boolean end) {
        return end ? ByteChunkImpl.EMPTY_END : ByteChunkImpl.EMPTY_SEG;
    }

    static @Nonnull InputStream asInputStream(@Nonnull ByteReader reader) {
        return new AsInputStream(reader);
    }

    private static final class ByteChunkImpl implements ByteChunk {

        private static final @Nonnull ByteChunkImpl EMPTY_END = new ByteChunkImpl(BytesKit.emptyBuffer(), true);
        private static final @Nonnull ByteChunkImpl EMPTY_SEG = new ByteChunkImpl(BytesKit.emptyBuffer(), false);

        private final @Nonnull ByteBuffer data;
        private final boolean end;

        private ByteChunkImpl(@Nonnull ByteBuffer data, boolean end) {
            this.data = data;
            this.end = end;
        }

        @Override
        public @Nonnull ByteBuffer data() {
            return data;
        }

        @Override
        public boolean end() {
            return end;
        }

        @Override
        public boolean equals(@Nullable Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof ByteChunk)) {
                return false;
            }
            ByteChunk other = (ByteChunk) obj;
            return end == other.end() && data.equals(other.data());
        }

        @Override
        public int hashCode() {
            return 31 * data.hashCode() + Boolean.hashCode(end);
        }

        @SuppressWarnings("MethodDoesntCallSuperMethod")
        @Override
        public @Nonnull ByteChunk clone() {
            ByteBuffer copy = ByteBuffer.allocate(data.remaining());
            int pos = data.position();
            int limit = data.limit();
            copy.put(data);
            data.position(pos);
            data.limit(limit);
            copy.flip();
            return new ByteChunkImpl(copy, end);
        }
    }

    private static final class ByteStreamReader extends AbstractByteReader {

        private final @Nonnull InputStream src;
        private final int bufSize;

        private ByteStreamReader(@Nonnull InputStream src, int bufSize) {
            this.src = src;
            this.bufSize = bufSize;
        }

        @Override
        public int available() throws IORuntimeException {
            try {
                return src.available();
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public @Nonnull ByteChunk read(int len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            byte[] data = IOKit.read0(src, len, bufSize, IOChecker.endChecker());
            if (data == null) {
                return ByteChunk.empty(true);
            }
            return ByteChunk.of(ByteBuffer.wrap(data), data.length < len);
        }

        @Override
        public @Nullable ByteBuffer readAll() throws IORuntimeException {
            byte[] buf = IOKit.read0(src, bufSize, IOChecker.endChecker());
            if (buf == null) {
                return null;
            }
            return ByteBuffer.wrap(buf);
        }

        @Override
        public long skip(long len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkSkip(len);
            if (len == 0) {
                return 0;
            }
            try {
                return skip0(len);
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        private long skip0(long len) throws IOException {
            long hasRead = 0;
            while (hasRead < len) {
                long onceSize = src.skip(len - hasRead);
                if (onceSize == 0) {
                    if (src.read() == -1) {
                        break;
                    } else {
                        hasRead++;
                    }
                }
                hasRead += onceSize;
            }
            return hasRead;
        }

        @Override
        public @Nonnull ByteChunk readAvailable(int len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            byte[] data = IOKit.read0(src, len, bufSize, IOChecker.availableChecker());
            if (data == null) {
                return ByteChunk.empty(true);
            }
            return ByteChunk.of(ByteBuffer.wrap(data), false);
        }

        @Override
        public @Nonnull ByteChunk readAvailable() throws IORuntimeException {
            byte[] data = IOKit.read0(src, bufSize, IOChecker.availableChecker());
            if (data == null) {
                return ByteChunk.empty(true);
            }
            return ByteChunk.of(ByteBuffer.wrap(data), false);
        }

        @Override
        public boolean markSupported() {
            return src.markSupported();
        }

        @Override
        public void mark() throws IORuntimeException {
            try {
                src.mark(Integer.MAX_VALUE);
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void reset() throws IORuntimeException {
            try {
                src.reset();
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void close() throws IORuntimeException {
            try {
                src.close();
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public @Nonnull InputStream asInputStream() {
            return src;
        }
    }

    private static final class ByteChannelReader extends AbstractByteReader {

        private final @Nonnull ReadableByteChannel src;
        private final int bufSize;

        private ByteChannelReader(@Nonnull ReadableByteChannel src, int bufSize) {
            this.src = src;
            this.bufSize = bufSize;
        }

        @Override
        public int available() {
            return 0;
        }

        @Override
        public @Nonnull ByteChunk read(int len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            ByteBuffer data = IOKit.read0(src, len, bufSize, IOChecker.endChecker());
            if (data == null) {
                return ByteChunk.empty(true);
            }
            return ByteChunk.of(data, data.remaining() < len);
        }

        @Override
        public @Nullable ByteBuffer readAll() throws IORuntimeException {
            return IOKit.read0(src, bufSize, IOChecker.endChecker());
        }

        @Override
        public long skip(long len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkSkip(len);
            if (len == 0) {
                return 0;
            }
            return skip0(len);
        }

        private long skip0(long len) {
            long hasRead = 0;
            int onceBufSize = (int) Math.min(len, bufSize);
            ByteBuffer buf = ByteBuffer.allocate(onceBufSize);
            while (hasRead < len) {
                int onceSize = IOKit.readTo0(
                    src, buf, (int) Math.min(onceBufSize, len - hasRead), IOChecker.endChecker()
                );
                if (onceSize < 0) {
                    return hasRead;
                }
                hasRead += onceSize;
            }
            return hasRead;
        }

        @Override
        public @Nonnull ByteChunk readAvailable(int len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            ByteBuffer data = IOKit.read0(src, len, bufSize, IOChecker.availableChecker());
            if (data == null) {
                return ByteChunk.empty(true);
            }
            return ByteChunk.of(data, false);
        }

        @Override
        public @Nonnull ByteChunk readAvailable() throws IORuntimeException {
            ByteBuffer data = IOKit.read0(src, bufSize, IOChecker.availableChecker());
            if (data == null) {
                return ByteChunk.empty(true);
            }
            return ByteChunk.of(data, false);
        }

        @Override
        public boolean markSupported() {
            return false;
        }

        @Override
        public void mark() throws IORuntimeException {
            throw new IORuntimeException("Mark/Reset is unsupported.");
        }

        @Override
        public void reset() throws IORuntimeException {
            throw new IORuntimeException("Mark/Reset is unsupported.");
        }

        @Override
        public void close() throws IORuntimeException {
            try {
                src.close();
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public @Nonnull InputStream asInputStream() {
            return Channels.newInputStream(src);
        }
    }

    private static abstract class InMemoryReader extends AbstractByteReader {

        @Override
        public @Nonnull ByteChunk readAvailable(int len) throws IllegalArgumentException, IORuntimeException {
            return read(len);
        }

    }

    private static final class ByteArrayReader extends InMemoryReader {

        private final byte @Nonnull [] src;
        private int pos;
        private final int end;
        private int mark;

        private ByteArrayReader(byte @Nonnull [] src, int off, int len) {
            this.src = src;
            this.pos = off;
            this.end = off + len;
            this.mark = pos;
        }

        @Override
        public int available() {
            return end - pos;
        }

        @Override
        public @Nonnull ByteChunk read(int len) throws IllegalArgumentException {
            IOChecker.checkLen(len);
            if (len == 0) {
                return ByteChunk.empty(false);
            }
            if (pos == end) {
                return ByteChunk.empty(true);
            }
            int remaining = end - pos;
            int actualLen = Math.min(remaining, len);
            ByteBuffer data = ByteBuffer.wrap(src, pos, actualLen).slice();
            pos += actualLen;
            return ByteChunk.of(data, remaining <= len);
        }

        @Override
        public @Nullable ByteBuffer readAll() throws IORuntimeException {
            if (pos >= end) {
                return null;
            }
            ByteBuffer ret = ByteBuffer.wrap(src, pos, end - pos);
            pos = end;
            return ret;
        }

        @Override
        public long skip(long len) throws IllegalArgumentException {
            IOChecker.checkSkip(len);
            return skip0(len);
        }

        private long skip0(long len) {
            if (len == 0) {
                return 0;
            }
            if (pos == end) {
                return 0;
            }
            int remaining = end - pos;
            int skipped = (int) Math.min(remaining, len);
            pos += skipped;
            return skipped;
        }

        @Override
        public @Nonnull ByteChunk readAvailable() throws IORuntimeException {
            return read(end - pos);
        }

        @Override
        public boolean markSupported() {
            return true;
        }

        @Override
        public void mark() {
            mark = pos;
        }

        @Override
        public void reset() {
            pos = mark;
        }

        @Override
        public void close() {
        }
    }

    private static final class ByteBufferReader extends InMemoryReader {

        private final @Nonnull ByteBuffer src;

        private ByteBufferReader(@Nonnull ByteBuffer src) {
            this.src = src;
        }

        @Override
        public int available() {
            return src.remaining();
        }

        @Override
        public @Nonnull ByteChunk read(int len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            if (len == 0) {
                return ByteChunk.empty(false);
            }
            if (!src.hasRemaining()) {
                return ByteChunk.empty(true);
            }
            int pos = src.position();
            int limit = src.limit();
            int newPos = (int) Math.min((long) pos + len, limit);
            src.limit(newPos);
            ByteBuffer data = src.slice();
            src.position(newPos);
            src.limit(limit);
            return ByteChunk.of(data, newPos >= limit);
        }

        @Override
        public @Nullable ByteBuffer readAll() throws IORuntimeException {
            if (!src.hasRemaining()) {
                return null;
            }
            ByteBuffer ret = src.slice();
            src.position(src.limit());
            return ret;
        }

        @Override
        public long skip(long len) throws IllegalArgumentException {
            IOChecker.checkSkip(len);
            return skip0(len);
        }

        private long skip0(long len) {
            if (len == 0) {
                return 0;
            }
            if (!src.hasRemaining()) {
                return 0;
            }
            int pos = src.position();
            int newPos = (int) Math.min((long) pos + len, src.limit());
            src.position(newPos);
            return newPos - pos;
        }

        @Override
        public @Nonnull ByteChunk readAvailable() throws IORuntimeException {
            return read(src.remaining());
        }

        @Override
        public boolean markSupported() {
            return true;
        }

        @Override
        public void mark() {
            src.mark();
        }

        @Override
        public void reset() throws IORuntimeException {
            try {
                src.reset();
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void close() {
        }
    }

    private static final class LimitedReader extends AbstractByteReader {

        private final @Nonnull ByteReader src;
        private final long limit;

        private long pos = 0;
        private long mark = 0;

        private LimitedReader(@Nonnull ByteReader src, long limit) {
            this.src = src;
            this.limit = limit;
        }

        @Override
        public int available() throws IORuntimeException {
            return Math.min(src.available(), MathKit.safeInt(limit - pos));
        }

        @Override
        public @Nonnull ByteChunk read(int len) throws IllegalArgumentException, IORuntimeException {
            return read(len, false);
        }

        @Override
        public @Nullable ByteBuffer readAll() throws IORuntimeException {
            if (pos >= limit) {
                return null;
            }
            BytesBuilder builder = new BytesBuilder();
            while (pos < limit) {
                int len = MathKit.safeInt(Math.min(limit - pos, IOKit.bufferSize()));
                ByteChunk chunk = read(len);
                if (chunk.data().hasRemaining()) {
                    builder.append(chunk.data());
                }
                if (chunk.end()) {
                    break;
                }
            }
            ByteBuffer data = builder.toByteBuffer();
            return data.hasRemaining() ? data : null;
        }

        @Override
        public long skip(long len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkSkip(len);
            if (len == 0) {
                return 0;
            }
            if (pos >= limit) {
                return 0;
            }
            long actualLen = Math.min(len, limit - pos);
            long skipped = src.skip(actualLen);
            pos += skipped;
            return skipped;
        }

        @Override
        public @Nonnull ByteChunk readAvailable(int len) throws IllegalArgumentException, IORuntimeException {
            return read(len, true);
        }

        @Override
        public @Nonnull ByteChunk readAvailable() throws IORuntimeException {
            if (pos >= limit) {
                return ByteChunk.empty(true);
            }
            BytesBuilder builder = new BytesBuilder();
            boolean end = false;
            while (pos < limit) {
                int len = MathKit.safeInt(Math.min(limit - pos, IOKit.bufferSize()));
                ByteChunk chunk = readAvailable(len);
                boolean hasData = chunk.data().hasRemaining();
                if (hasData) {
                    builder.append(chunk.data());
                }
                if (chunk.end()) {
                    end = true;
                    break;
                }
                if (!hasData) {
                    break;
                }
            }
            return newSeg(builder.toByteBuffer(), end);
        }

        private @Nonnull ByteChunk read(
            int len, boolean available
        ) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            if (len == 0) {
                return ByteChunk.empty(false);
            }
            if (pos >= limit) {
                return ByteChunk.empty(true);
            }
            int maxLen = (int) Math.min(len, limit - pos);
            ByteChunk segment = available ? src.readAvailable(maxLen) : src.read(maxLen);
            pos += segment.data().remaining();
            if (!segment.end()) {
                if (pos >= limit) {
                    return newSeg(segment.data(), true);
                }
            }
            return segment;
        }

        @Override
        public boolean markSupported() {
            return src.markSupported();
        }

        @Override
        public void mark() throws IORuntimeException {
            src.mark();
            mark = pos;
        }

        @Override
        public void reset() throws IORuntimeException {
            src.reset();
            pos = mark;
        }

        @Override
        public void close() throws IORuntimeException {
            src.close();
        }
    }

    private static final class AsInputStream extends AbstractInputStream {

        private final @Nonnull ByteReader in;
        private byte @Nullable [] oneByte;

        private AsInputStream(@Nonnull ByteReader in) {
            this.in = in;
        }

        @Override
        public int read() throws IOException {
            try {
                if (oneByte == null) {
                    oneByte = new byte[1];
                }
                int ret = in.readTo(oneByte);
                return ret < 0 ? -1 : oneByte[0] & 0xFF;
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        @Override
        protected int doRead(byte @Nonnull [] b, int off, int len) throws IOException {
            try {
                return in.readTo(b, off, len);
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        @Override
        public long skip(long n) throws IOException {
            if (n <= 0) {
                return 0;
            }
            try {
                return in.skip(n);
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        @Override
        public boolean markSupported() {
            return in.markSupported();
        }

        @Override
        public void mark(int readAheadLimit) {
            in.mark();
        }

        @Override
        public void reset() throws IOException {
            try {
                in.reset();
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        @Override
        public void close() throws IOException {
            try {
                in.close();
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        @Override
        public int available() {
            return in.available();
        }
    }

    private ByteReaderBack() {
    }
}
