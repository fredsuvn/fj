package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.chars.CharsKit;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory and implementation backing {@link ByteProcessor}.
 */
final class ByteProcessorBack {

    static @Nonnull ByteProcessor from(@Nonnull InputStream src) {
        return from(ByteReader.from(src));
    }

    static @Nonnull ByteProcessor from(byte @Nonnull [] src) {
        return from(ByteReader.from(src));
    }

    static @Nonnull ByteProcessor from(
        byte @Nonnull [] src, int off, int len
    ) throws IndexOutOfBoundsException {
        return from(ByteReader.from(src, off, len));
    }

    static @Nonnull ByteProcessor from(@Nonnull ByteBuffer src) {
        return from(ByteReader.from(src));
    }

    static @Nonnull ByteProcessor from(@Nonnull ByteReader src) {
        return new Processor(src);
    }

    private static final class Processor implements ByteProcessor {

        private final @Nonnull ByteReader src;
        private long readLimit = -1;
        private int readBlockSize = IOKit.bufferSize();
        private @Nullable List<@Nonnull ByteTransformer> transformers = null;

        private Processor(@Nonnull ByteReader src) {
            this.src = src;
        }

        @Override
        public @Nonnull ByteProcessor readLimit(long readLimit) throws IllegalArgumentException {
            IOChecker.checkReadLimit(readLimit);
            this.readLimit = readLimit;
            return this;
        }

        @Override
        public @Nonnull ByteProcessor readBlockSize(int readBlockSize) throws IllegalArgumentException {
            IOChecker.checkReadBlockSize(readBlockSize);
            this.readBlockSize = readBlockSize;
            return this;
        }

        @Override
        public @Nonnull ByteProcessor transformer(@Nonnull ByteTransformer transformer) {
            if (transformers == null) {
                transformers = new ArrayList<>();
            }
            transformers.add(transformer);
            return this;
        }

        @Override
        public long processTo(@Nonnull OutputStream dst) throws IORuntimeException {
            try {
                if (transformers == null) {
                    ByteReader reader = readLimit < 0 ? src : src.limited(readLimit);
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
        public long processTo(@Nonnull WritableByteChannel dst) throws IORuntimeException {
            try {
                if (transformers == null) {
                    ByteReader reader = readLimit < 0 ? src : src.limited(readLimit);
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
        public long processTo(byte @Nonnull [] dst) throws IORuntimeException {
            try {
                OutputStream out = IOKit.wrapOutputStream(dst);
                if (transformers == null) {
                    ByteReader reader = readLimit < 0 ? src : src.limited(readLimit);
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
        public long processTo(byte @Nonnull [] dst, int off) throws IndexOutOfBoundsException, IORuntimeException {
            OutputStream out = IOKit.wrapOutputStream(dst, off, dst.length - off);
            try {
                if (transformers == null) {
                    ByteReader reader = readLimit < 0 ? src : src.limited(readLimit);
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
        public long processTo(@Nonnull ByteBuffer dst) throws IORuntimeException {
            try {
                OutputStream out = IOKit.wrapOutputStream(dst);
                if (transformers == null) {
                    ByteReader reader = readLimit < 0 ? src : src.limited(readLimit);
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
            return new String(toByteArray(), CharsKit.defaultCharset());
        }

        @Override
        public @Nonnull String toString() {
            return "ByteProcessor{readLimit=" + readLimit + ", readBlockSize=" + readBlockSize + "}";
        }

        private long process(
            @Nonnull Object dst, @Nonnull List<@Nonnull ByteTransformer> transformers
        ) throws Exception {
            ByteReader reader = readLimit < 0 ? src : src.limited(readLimit);
            long sourceCount = 0;
            long writtenCount = 0;
            while (true) {
                ByteChunk block = reader.read(readBlockSize);
                ByteBuffer data = block.data();
                sourceCount += data.remaining();
                boolean end = block.end();
                for (ByteTransformer transformer : transformers) {
                    data = transformer.transform(data, end);
                }
                writtenCount += writeTo(data, dst);
                if (end) {
                    break;
                }
            }
            return sourceCount == 0L && writtenCount == 0L ? -1L : writtenCount;
        }

        private int writeTo(@Nonnull ByteBuffer data, @Nonnull Object dst) {
            if (!data.hasRemaining()) {
                return 0;
            }
            if (dst instanceof OutputStream) {
                return BufferKit.readTo(data, (OutputStream) dst);
            } else if (dst instanceof WritableByteChannel) {
                return BufferKit.readTo(data, (WritableByteChannel) dst);
            } else {
                throw new UnsupportedOperationException("Unsupported destination: " + dst.getClass() + ".");
            }
        }

        @Override
        public @Nonnull InputStream asInputStream() {
            ByteReader reader = readLimit < 0 ? src : src.limited(readLimit);
            if (transformers == null) {
                return reader.asInputStream();
            }
            return new ProcessorInputStream(reader, readBlockSize, transformers);
        }

        @Override
        public @Nonnull ByteReader asByteReader() {
            if (transformers == null) {
                return readLimit < 0 ? src : src.limited(readLimit);
            }
            return ByteReader.from(asInputStream());
        }
    }

    private static final class ProcessorInputStream extends InputStream {

        private final @Nonnull ByteReader reader;
        private final int readBlockSize;
        private final @Nonnull List<@Nonnull ByteTransformer> transformers;

        private @Nullable ByteChunk nextSeg = null;
        private boolean closed = false;

        private ProcessorInputStream(
            @Nonnull ByteReader reader, int readBlockSize, @Nonnull List<@Nonnull ByteTransformer> transformers
        ) {
            this.reader = reader;
            this.readBlockSize = readBlockSize;
            this.transformers = transformers;
        }

        private @Nonnull ByteChunk nextSeg() throws IOException {
            ByteChunk block;
            try {
                block = reader.read(readBlockSize);
            } catch (RuntimeException e) {
                throw new IOException(e);
            }
            ByteBuffer data = block.data();
            boolean end = block.end();
            for (ByteTransformer transformer : transformers) {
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
            return ByteChunk.of(data, end);
        }

        @Override
        public int read() throws IOException {
            checkClosed();
            while (true) {
                if (nextSeg == null) {
                    nextSeg = nextSeg();
                }
                if (nextSeg == ByteChunk.empty(true)) {
                    return -1;
                }
                if (nextSeg.data().hasRemaining()) {
                    return nextSeg.data().get() & 0xff;
                }
                if (nextSeg.end()) {
                    nextSeg = ByteChunk.empty(true);
                    return -1;
                }
                nextSeg = null;
            }
        }

        @Override
        public int read(byte @Nonnull [] b) throws IOException {
            return read(b, 0, b.length);
        }

        @Override
        public int read(byte @Nonnull [] dst, int off, int len) throws IOException {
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
            if (n <= 0) {
                return 0;
            }
            return read0(null, 0, n);
        }

        private int read0(byte @Nullable [] dst, int off, long len) throws IOException {
            int pos = 0;
            while (pos < len) {
                if (nextSeg == null) {
                    nextSeg = nextSeg();
                }
                if (nextSeg == ByteChunk.empty(true)) {
                    break;
                }
                ByteBuffer data = nextSeg.data();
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
                    nextSeg = ByteChunk.empty(true);
                    break;
                }
                nextSeg = null;
            }
            return pos == 0 ? (dst == null ? 0 : -1) : pos;
        }

        @Override
        public int available() {
            return nextSeg == null ? 0 : nextSeg.data().remaining();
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

    private ByteProcessorBack() {
    }
}
