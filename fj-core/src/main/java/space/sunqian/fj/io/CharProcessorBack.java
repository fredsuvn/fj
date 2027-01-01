package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory and implementation backing {@link CharProcessor}.
 */
final class CharProcessorBack {

    static @Nonnull CharProcessor from(@Nonnull Reader src) {
        return from(CharReader.from(src));
    }

    static @Nonnull CharProcessor from(char @Nonnull [] src) {
        return from(CharReader.from(src));
    }

    static @Nonnull CharProcessor from(
        char @Nonnull [] src, int off, int len
    ) throws IndexOutOfBoundsException {
        return from(CharReader.from(src, off, len));
    }

    static @Nonnull CharProcessor from(@Nonnull CharSequence src) {
        return from(CharReader.from(src));
    }

    static @Nonnull CharProcessor from(
        @Nonnull CharSequence src, int start, int end
    ) throws IndexOutOfBoundsException {
        return from(CharReader.from(src, start, end));
    }

    static @Nonnull CharProcessor from(@Nonnull CharBuffer src) {
        return from(CharReader.from(src));
    }

    static @Nonnull CharProcessor from(@Nonnull CharReader src) {
        return new Processor(src);
    }

    private static final class Processor implements CharProcessor {

        private final @Nonnull CharReader src;
        private long readLimit = -1;
        private int readBlockSize = IOKit.bufferSize();
        private @Nullable List<@Nonnull CharTransformer> transformers = null;

        private Processor(@Nonnull CharReader src) {
            this.src = src;
        }

        @Override
        public @Nonnull CharProcessor readLimit(long readLimit) throws IllegalArgumentException {
            IOChecker.checkReadLimit(readLimit);
            this.readLimit = readLimit;
            return this;
        }

        @Override
        public @Nonnull CharProcessor readBlockSize(int readBlockSize) throws IllegalArgumentException {
            IOChecker.checkReadBlockSize(readBlockSize);
            this.readBlockSize = readBlockSize;
            return this;
        }

        @Override
        public @Nonnull CharProcessor transformer(@Nonnull CharTransformer transformer) {
            if (transformers == null) {
                transformers = new ArrayList<>();
            }
            transformers.add(transformer);
            return this;
        }

        @Override
        public long processTo(@Nonnull Appendable dst) throws IORuntimeException {
            try {
                if (transformers == null) {
                    CharReader reader = readLimit < 0 ? src : src.limited(readLimit);
                    return reader.readTo(dst);
                }
                return process(dst, transformers);
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public long processTo(char @Nonnull [] dst) throws IORuntimeException {
            try {
                Writer out = IOKit.wrapWriter(dst);
                if (transformers == null) {
                    CharReader reader = readLimit < 0 ? src : src.limited(readLimit);
                    return reader.readTo(out);
                }
                return process(out, transformers);
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public long processTo(char @Nonnull [] dst, int off) throws IndexOutOfBoundsException, IORuntimeException {
            Writer out = IOKit.wrapWriter(dst, off, dst.length - off);
            try {
                if (transformers == null) {
                    CharReader reader = readLimit < 0 ? src : src.limited(readLimit);
                    return reader.readTo(out);
                }
                return process(out, transformers);
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public long processTo(@Nonnull CharBuffer dst) throws IORuntimeException {
            try {
                Writer out = IOKit.wrapWriter(dst);
                if (transformers == null) {
                    CharReader reader = readLimit < 0 ? src : src.limited(readLimit);
                    return reader.readTo(out);
                }
                return process(out, transformers);
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public @Nonnull String asString() {
            return new String(toCharArray());
        }

        @Override
        public @Nonnull String toString() {
            return "CharProcessor{readLimit=" + readLimit + ", readBlockSize=" + readBlockSize + "}";
        }

        private long process(
            @Nonnull Object dst, @Nonnull List<@Nonnull CharTransformer> transformers
        ) throws Exception {
            CharReader reader = readLimit < 0 ? src : src.limited(readLimit);
            long sourceCount = 0;
            long writtenCount = 0;
            while (true) {
                CharChunk block = reader.read(readBlockSize);
                CharBuffer data = block.data();
                sourceCount += data.remaining();
                boolean end = block.end();
                for (CharTransformer transformer : transformers) {
                    data = transformer.transform(data, end);
                }
                writtenCount += writeTo(data, dst);
                if (end) {
                    break;
                }
            }
            return sourceCount == 0L && writtenCount == 0L ? -1L : writtenCount;
        }

        private int writeTo(@Nonnull CharBuffer data, @Nonnull Object dst) {
            if (!data.hasRemaining()) {
                return 0;
            }
            if (dst instanceof Appendable) {
                return BufferKit.readTo(data, (Appendable) dst);
            } else {
                throw new UnsupportedOperationException("Unsupported destination: " + dst.getClass() + ".");
            }
        }

        @Override
        public @Nonnull Reader asReader() {
            CharReader reader = readLimit < 0 ? src : src.limited(readLimit);
            if (transformers == null) {
                return reader.asReader();
            }
            return new ProcessorReader(reader, readBlockSize, transformers);
        }

        @Override
        public @Nonnull CharReader asCharReader() {
            if (transformers == null) {
                return readLimit < 0 ? src : src.limited(readLimit);
            }
            return CharReader.from(asReader());
        }
    }

    private static final class ProcessorReader extends Reader {

        private final @Nonnull CharReader reader;
        private final int readBlockSize;
        private final @Nonnull List<@Nonnull CharTransformer> transformers;

        private @Nullable CharChunk nextSeg = null;
        private boolean closed = false;

        private ProcessorReader(
            @Nonnull CharReader reader, int readBlockSize, @Nonnull List<@Nonnull CharTransformer> transformers
        ) {
            this.reader = reader;
            this.readBlockSize = readBlockSize;
            this.transformers = transformers;
        }

        private @Nonnull CharChunk nextSeg() throws IOException {
            CharChunk block;
            try {
                block = reader.read(readBlockSize);
            } catch (RuntimeException e) {
                throw new IOException(e);
            }
            CharBuffer data = block.data();
            boolean end = block.end();
            for (CharTransformer transformer : transformers) {
                try {
                    data = transformer.transform(data, end);
                } catch (RuntimeException e) {
                    throw e;
                } catch (Exception e) {
                    throw new IOException(e);
                }
            }
            if (data == block.data()) {
                return block;
            }
            return CharChunk.of(data, end);
        }

        @Override
        public int read() throws IOException {
            checkClosed();
            while (true) {
                if (nextSeg == null) {
                    nextSeg = nextSeg();
                }
                if (nextSeg == CharChunk.empty(true)) {
                    return -1;
                }
                if (nextSeg.data().hasRemaining()) {
                    return nextSeg.data().get();
                }
                if (nextSeg.end()) {
                    nextSeg = CharChunk.empty(true);
                    return -1;
                }
                nextSeg = null;
            }
        }

        @Override
        public int read(char @Nonnull [] b) throws IOException {
            return read(b, 0, b.length);
        }

        @Override
        public int read(char @Nonnull [] dst, int off, int len) throws IOException {
            checkClosed();
            IOChecker.checkOffLen(off, len, dst.length);
            if (len == 0) {
                return 0;
            }
            return read0(dst, off, len);
        }

        @Override
        public long skip(long n) throws IOException {
            checkClosed();
            if (n < 0L) {
                throw new IllegalArgumentException("skip value is negative");
            }
            if (n == 0) {
                return 0;
            }
            return read0(null, 0, n);
        }

        private int read0(char @Nullable [] dst, int off, long len) throws IOException {
            int pos = 0;
            while (pos < len) {
                if (nextSeg == null) {
                    nextSeg = nextSeg();
                }
                if (nextSeg == CharChunk.empty(true)) {
                    break;
                }
                CharBuffer data = nextSeg.data();
                if (data.hasRemaining()) {
                    int readSize = (int) Math.min(data.remaining(), len - pos);
                    if (dst != null) {
                        data.get(dst, pos + off, readSize);
                    } else {
                        data.position(data.position() + readSize);
                    }
                    pos += readSize;
                    continue;
                }
                if (nextSeg.end()) {
                    nextSeg = CharChunk.empty(true);
                    break;
                }
                nextSeg = null;
            }
            return pos == 0 ? (dst == null ? 0 : -1) : pos;
        }

        @Override
        public void close() throws IOException {
            if (closed) {
                return;
            }
            try {
                reader.close();
            } catch (Exception e) {
                throw new IOException(e);
            }
            closed = true;
        }

        private void checkClosed() throws IOException {
            if (closed) {
                throw new IOException("Stream closed.");
            }
        }
    }

    private CharProcessorBack() {
    }
}
