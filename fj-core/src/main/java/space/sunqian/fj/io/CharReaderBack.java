package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.chars.CharsBuilder;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.math.MathKit;

import java.io.IOException;
import java.io.Reader;
import java.nio.CharBuffer;

final class CharReaderBack {

    static @Nonnull CharReader from(@Nonnull Reader src, int bufSize) throws IllegalArgumentException {
        IOChecker.checkBufSize(bufSize);
        return new CharStreamReader(src, bufSize);
    }

    static @Nonnull CharReader from(char @Nonnull [] src, int off, int len) throws IndexOutOfBoundsException {
        IOChecker.checkOffLen(off, len, src.length);
        return new CharArrayReader(src, off, len);
    }

    static @Nonnull CharReader from(@Nonnull CharSequence src, int start, int end) throws IndexOutOfBoundsException {
        IOChecker.checkStartEnd(start, end, src.length());
        return new CharSequenceReader(src, start, end);
    }

    static @Nonnull CharReader from(@Nonnull CharBuffer src) {
        return new CharBufferReader(src);
    }

    static @Nonnull CharReader limited(@Nonnull CharReader reader, long limit) throws IllegalArgumentException {
        IOChecker.checkLimit(limit);
        return new LimitedReader(reader, limit);
    }

    static @Nonnull CharChunk newSeg(@Nonnull CharBuffer data, boolean end) {
        return new CharChunkImpl(data, end);
    }

    static @Nonnull CharChunk emptySeg(boolean end) {
        return end ? CharChunkImpl.EMPTY_END : CharChunkImpl.EMPTY_SEG;
    }

    static @Nonnull Reader asReader(@Nonnull CharReader reader) {
        return new AsReader(reader);
    }

    private static final class CharChunkImpl implements CharChunk {

        private static final @Nonnull CharChunkImpl EMPTY_END = new CharChunkImpl(CharsKit.emptyBuffer(), true);
        private static final @Nonnull CharChunkImpl EMPTY_SEG = new CharChunkImpl(CharsKit.emptyBuffer(), false);

        private final @Nonnull CharBuffer data;
        private final boolean end;

        private CharChunkImpl(@Nonnull CharBuffer data, boolean end) {
            this.data = data;
            this.end = end;
        }

        @Override
        public @Nonnull CharBuffer data() {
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
            if (!(obj instanceof CharChunk)) {
                return false;
            }
            CharChunk other = (CharChunk) obj;
            return end == other.end() && data.equals(other.data());
        }

        @Override
        public int hashCode() {
            return 31 * data.hashCode() + Boolean.hashCode(end);
        }

        @SuppressWarnings("MethodDoesntCallSuperMethod")
        @Override
        public @Nonnull CharChunk clone() {
            CharBuffer copy = CharBuffer.allocate(data.remaining());
            int pos = data.position();
            int limit = data.limit();
            copy.put(data);
            data.position(pos);
            data.limit(limit);
            copy.flip();
            return CharChunk.of(copy, end);
        }
    }

    private static final class CharStreamReader extends AbstractCharReader {

        private final @Nonnull Reader src;
        private final int bufSize;

        private CharStreamReader(@Nonnull Reader src, int bufSize) {
            this.src = src;
            this.bufSize = bufSize;
        }

        @Override
        public int available() {
            return 0;
        }

        @Override
        public @Nonnull CharChunk read(int len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            char[] data = IOKit.read0(src, len, bufSize, IOChecker.endChecker());
            if (data == null) {
                return CharChunk.empty(true);
            }
            return CharChunk.of(CharBuffer.wrap(data), data.length < len);
        }

        @Override
        public @Nullable CharBuffer readAll() throws IORuntimeException {
            char[] buf = IOKit.read0(src, bufSize, IOChecker.endChecker());
            if (buf == null) {
                return null;
            }
            return CharBuffer.wrap(buf);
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

        private long skip0(long len) throws Exception {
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
        public @Nonnull CharChunk readAvailable(int len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            char[] data = IOKit.read0(src, len, bufSize, IOChecker.availableChecker());
            if (data == null) {
                return CharChunk.empty(true);
            }
            return CharChunk.of(CharBuffer.wrap(data), false);
        }

        @Override
        public @Nonnull CharChunk readAvailable() throws IORuntimeException {
            char[] data = IOKit.read0(src, bufSize, IOChecker.availableChecker());
            if (data == null) {
                return CharChunk.empty(true);
            }
            return CharChunk.of(CharBuffer.wrap(data), false);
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
        public @Nonnull Reader asReader() {
            return src;
        }
    }

    private static abstract class InMemoryReader extends AbstractCharReader {

        @Override
        public @Nonnull CharChunk readAvailable(int len) throws IllegalArgumentException, IORuntimeException {
            return read(len);
        }

    }

    private static final class CharArrayReader extends InMemoryReader {

        private final char @Nonnull [] src;
        private int pos;
        private final int end;
        private int mark;

        private CharArrayReader(char @Nonnull [] src, int offset, int length) {
            this.src = src;
            this.pos = offset;
            this.end = offset + length;
            this.mark = pos;
        }

        @Override
        public int available() {
            return end - pos;
        }

        @Override
        public @Nonnull CharChunk read(int len) throws IllegalArgumentException {
            IOChecker.checkLen(len);
            if (len == 0) {
                return CharChunk.empty(false);
            }
            if (pos == end) {
                return CharChunk.empty(true);
            }
            int remaining = end - pos;
            int actualLen = Math.min(remaining, len);
            CharBuffer data = CharBuffer.wrap(src, pos, actualLen).slice();
            pos += actualLen;
            return CharChunk.of(data, remaining <= len);
        }

        @Override
        public @Nullable CharBuffer readAll() throws IORuntimeException {
            if (pos >= end) {
                return null;
            }
            CharBuffer ret = CharBuffer.wrap(src, pos, end - pos);
            pos = end;
            return ret;
        }

        @Override
        public long skip(long len) throws IllegalArgumentException {
            IOChecker.checkSkip(len);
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
        public @Nonnull CharChunk readAvailable() throws IORuntimeException {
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

    private static final class CharSequenceReader extends InMemoryReader {

        private final @Nonnull CharSequence src;
        private final int endPos;
        private int pos;
        private int mark;

        private CharSequenceReader(@Nonnull CharSequence src, int start, int end) {
            this.src = src;
            this.pos = start;
            this.endPos = end;
            this.mark = pos;
        }

        @Override
        public int available() {
            return endPos - pos;
        }

        @Override
        public @Nonnull CharChunk read(int len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            if (len == 0) {
                return CharChunk.empty(false);
            }
            if (pos == endPos) {
                return CharChunk.empty(true);
            }
            int remaining = endPos - pos;
            int actualLen = Math.min(remaining, len);
            CharBuffer data = CharBuffer.wrap(src, pos, pos + actualLen).slice();
            pos += actualLen;
            return CharChunk.of(data, remaining <= len);
        }

        @Override
        public @Nullable CharBuffer readAll() throws IORuntimeException {
            if (pos >= endPos) {
                return null;
            }
            CharBuffer ret = CharBuffer.wrap(src, pos, endPos);
            pos = endPos;
            return ret;
        }

        @Override
        public long skip(long len) throws IllegalArgumentException {
            IOChecker.checkSkip(len);
            if (len == 0) {
                return 0;
            }
            if (pos == endPos) {
                return 0;
            }
            int remaining = endPos - pos;
            int skipped = (int) Math.min(remaining, len);
            pos += skipped;
            return skipped;
        }

        @Override
        public @Nonnull CharChunk readAvailable() throws IORuntimeException {
            return read(endPos - pos);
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

    private static final class CharBufferReader extends InMemoryReader {

        private final @Nonnull CharBuffer src;

        private CharBufferReader(@Nonnull CharBuffer src) {
            this.src = src;
        }

        @Override
        public int available() {
            return src.remaining();
        }

        @Override
        public @Nonnull CharChunk read(int len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            if (len == 0) {
                return CharChunk.empty(false);
            }
            if (!src.hasRemaining()) {
                return CharChunk.empty(true);
            }
            int pos = src.position();
            int limit = src.limit();
            int newPos = (int) Math.min((long) pos + len, limit);
            src.limit(newPos);
            CharBuffer data = src.slice();
            src.position(newPos);
            src.limit(limit);
            return CharChunk.of(data, newPos >= limit);
        }

        @Override
        public @Nullable CharBuffer readAll() throws IORuntimeException {
            if (!src.hasRemaining()) {
                return null;
            }
            CharBuffer ret = src.slice();
            src.position(src.limit());
            return ret;
        }

        @Override
        public long skip(long len) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkSkip(len);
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
        public @Nonnull CharChunk readAvailable() throws IORuntimeException {
            return read(src.remaining());
        }

        @Override
        public boolean markSupported() {
            return true;
        }

        @Override
        public void mark() throws IORuntimeException {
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
        public void close() throws IORuntimeException {
        }
    }

    private static final class LimitedReader extends AbstractCharReader {

        private final @Nonnull CharReader src;
        private final long limit;

        private long pos = 0;
        private long mark = 0;

        private LimitedReader(@Nonnull CharReader src, long limit) {
            this.src = src;
            this.limit = limit;
        }

        @Override
        public int available() throws IORuntimeException {
            return Math.min(src.available(), MathKit.safeInt(limit - pos));
        }

        @Override
        public @Nonnull CharChunk read(int len) throws IllegalArgumentException, IORuntimeException {
            return read(len, false);
        }

        @Override
        public @Nullable CharBuffer readAll() throws IORuntimeException {
            if (pos >= limit) {
                return null;
            }
            CharsBuilder builder = new CharsBuilder();
            while (pos < limit) {
                int len = MathKit.safeInt(Math.min(limit - pos, IOKit.bufferSize()));
                CharChunk chunk = read(len);
                if (chunk.data().hasRemaining()) {
                    builder.append(chunk.data());
                }
                if (chunk.end()) {
                    break;
                }
            }
            CharBuffer data = builder.toCharBuffer();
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
        public @Nonnull CharChunk readAvailable(int len) throws IllegalArgumentException, IORuntimeException {
            return read(len, true);
        }

        @Override
        public @Nonnull CharChunk readAvailable() throws IORuntimeException {
            if (pos >= limit) {
                return CharChunk.empty(true);
            }
            CharsBuilder builder = new CharsBuilder();
            boolean end = false;
            while (pos < limit) {
                int len = MathKit.safeInt(Math.min(limit - pos, IOKit.bufferSize()));
                CharChunk chunk = readAvailable(len);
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
            return newSeg(builder.toCharBuffer(), end);
        }

        private @Nonnull CharChunk read(
            int len, boolean available
        ) throws IllegalArgumentException, IORuntimeException {
            IOChecker.checkLen(len);
            if (len == 0) {
                return CharChunk.empty(false);
            }
            if (pos >= limit) {
                return CharChunk.empty(true);
            }
            int maxLen = (int) Math.min(len, limit - pos);
            CharChunk segment = available ? src.readAvailable(maxLen) : src.read(maxLen);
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

    private static final class AsReader extends AbstractReader {

        private final @Nonnull CharReader in;
        private char @Nullable [] oneChar;

        private AsReader(@Nonnull CharReader in) {
            this.in = in;
        }

        @Override
        public int read() throws IOException {
            try {
                if (oneChar == null) {
                    oneChar = new char[1];
                }
                int ret = in.readTo(oneChar);
                return ret < 0 ? -1 : oneChar[0];
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        @Override
        protected int doRead(char @Nonnull [] b, int off, int len) throws IOException {
            try {
                return in.readTo(b, off, len);
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        @Override
        public long skip(long n) throws IllegalArgumentException, IOException {
            try {
                return in.skip(n);
            } catch (IllegalArgumentException e) {
                throw e;
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        @Override
        public boolean markSupported() {
            return in.markSupported();
        }

        @Override
        public void mark(int readAheadLimit) throws IOException {
            try {
                in.mark();
            } catch (Exception e) {
                throw new IOException(e);
            }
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
    }

    private CharReaderBack() {
    }
}
