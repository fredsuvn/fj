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

final class ByteProcessorBack implements ByteProcessor {

    private final @Nonnull ByteInput src;
    private long readLimit = -1;
    private int readBlockSize = IOKit.bufferSize();
    private @Nullable List<@Nonnull ByteTransformer> transformers = null;

    ByteProcessorBack(@Nonnull ByteInput src) {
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
                ByteInput reader = readLimit < 0 ? src : src.limited(readLimit);
                return reader.readTo(dst);
            }
            return process(dst, transformers);
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    @Override
    public long processTo(@Nonnull WritableByteChannel dst) throws IORuntimeException {
        try {
            if (transformers == null) {
                ByteInput reader = readLimit < 0 ? src : src.limited(readLimit);
                return reader.readTo(dst);
            }
            return process(dst, transformers);
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    @Override
    public long processTo(byte @Nonnull [] dst) throws IORuntimeException {
        try {
            OutputStream out = IOKit.newOutputStream(dst);
            if (transformers == null) {
                ByteInput reader = readLimit < 0 ? src : src.limited(readLimit);
                return reader.readTo(out);
            }
            return process(out, transformers);
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    @Override
    public long processTo(byte @Nonnull [] dst, int off) throws IndexOutOfBoundsException, IORuntimeException {
        OutputStream out = IOKit.newOutputStream(dst, off, dst.length - off);
        try {
            if (transformers == null) {
                ByteInput reader = readLimit < 0 ? src : src.limited(readLimit);
                return reader.readTo(out);
            }
            return process(out, transformers);
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    @Override
    public long processTo(@Nonnull ByteBuffer dst) throws IORuntimeException {
        try {
            OutputStream out = IOKit.newOutputStream(dst);
            if (transformers == null) {
                ByteInput reader = readLimit < 0 ? src : src.limited(readLimit);
                return reader.readTo(out);
            }
            return process(out, transformers);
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

    private long process(@Nonnull Object dst, @Nonnull List<@Nonnull ByteTransformer> transformers) throws Exception {
        ByteInput reader = readLimit < 0 ? src : src.limited(readLimit);
        long count = 0;
        while (true) {
            ByteChunk block = reader.read(readBlockSize);
            ByteBuffer data = block.data();
            count += data.remaining();
            boolean end = block.end();
            for (ByteTransformer transformer : transformers) {
                if (data == null) {
                    break;
                }
                data = transformer.transform(data, end);
            }
            if (data != null) {
                writeTo(data, dst);
            }
            if (end) {
                break;
            }
        }
        return count == 0L ? -1 : count;
    }

    private void writeTo(@Nonnull ByteBuffer data, @Nonnull Object dst) {
        if (dst instanceof OutputStream) {
            BufferKit.readTo(data, (OutputStream) dst);
        } else if (dst instanceof WritableByteChannel) {
            BufferKit.readTo(data, (WritableByteChannel) dst);
        } else {
            throw new UnsupportedOperationException("Unsupported destination: " + dst.getClass() + ".");
        }
    }

    @Override
    public @Nonnull InputStream asInputStream() {
        ByteInput reader = readLimit < 0 ? src : src.limited(readLimit);
        if (transformers == null) {
            return reader.asInputStream();
        }
        return new EncoderInputStream(reader, readBlockSize, transformers);
    }

    @Override
    public @Nonnull ByteInput asByteInput() {
        if (transformers == null) {
            return readLimit < 0 ? src : src.limited(readLimit);
        }
        return ByteInput.from(asInputStream());
    }

    private static final class EncoderInputStream extends InputStream {

        private final @Nonnull ByteInput reader;
        private final int readBlockSize;
        private final @Nonnull List<@Nonnull ByteTransformer> transformers;

        private @Nullable ByteChunk nextSeg = null;
        private boolean closed = false;

        private EncoderInputStream(
            @Nonnull ByteInput reader, int readBlockSize, @Nonnull List<@Nonnull ByteTransformer> transformers
        ) {
            this.reader = reader;
            this.readBlockSize = readBlockSize;
            this.transformers = transformers;
        }

        private @Nonnull ByteChunk nextSeg() throws IOException {
            try {
                ByteChunk next;
                do {
                    next = next();
                } while (next == null);
                return next;
            } catch (Exception e) {
                throw new IOException(e);
            }
        }

        private @Nullable ByteChunk next() throws Exception {
            ByteChunk block = reader.read(readBlockSize);
            ByteBuffer data = block.data();
            boolean end = block.end();
            for (ByteTransformer transformer : transformers) {
                if (data == null) {
                    break;
                }
                data = transformer.transform(data, end);
            }
            if (data == null) {
                return null;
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
}
