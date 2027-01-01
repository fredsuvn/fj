package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.Unmodifiable;
import space.sunqian.fj.base.bytes.BytesBuilder;

import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Skeletal implementation of {@link ByteReader}. It provides the reading templates, the recorder support, the
 * {@code readTo} and {@code availableTo} operation matrix based on {@link #doRead(int)} and
 * {@link #doReadAvailable(int)}, and the {@link #limited(long)} operation.
 * <p>
 * Subclasses implement the core read operations, {@link #doClose()}, and the availability and mark/reset operations.
 *
 * @author sunqian
 */
public abstract class AbstractByteReader implements ByteReader {

    private final @Nonnull List<Recorder> recorders = new ArrayList<>();

    /**
     * Returns the buffer size used by the bulk read operations. The default is {@link IOKit#bufferSize()}.
     *
     * @return the buffer size used by the bulk read operations
     */
    protected int bufferSize() {
        return IOKit.bufferSize();
    }

    /**
     * Reads and returns the next specified length of data chunk. This method validates the length, delegates to
     * {@link #doRead(int)}, records the returned data if a recorder requests it, and returns the chunk unchanged.
     *
     * @param len the specified length to read, must {@code >= 0}
     * @return the next data chunk
     * @throws IllegalArgumentException if the specified length {@code < 0}
     * @throws IORuntimeException       if an I/O error occurs
     */
    @Override
    public final @Nonnull ByteChunk read(int len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        ByteChunk chunk = doRead(len);
        recordRead(chunk.data());
        return chunk;
    }

    /**
     * Reads all remaining data from this reader and returns it as a buffer, recording the returned data if a recorder
     * requests it.
     *
     * @return all remaining data as a buffer, or {@code null} if no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public final @Nullable ByteBuffer readAll() throws IORuntimeException {
        ByteBuffer data = doReadAll();
        if (data != null) {
            recordRead(data);
        }
        return data;
    }

    /**
     * Skips the next specified length of data chunk. When a bound recorder records skipped data, this method consumes
     * and copies the skipped data through {@link #doRead(int)}; otherwise it delegates to {@link #doSkip(long)}.
     *
     * @param len the specified length to skip, must {@code >= 0}
     * @return the actual skipped length
     * @throws IllegalArgumentException if the specified length {@code < 0}
     * @throws IORuntimeException       if an I/O error occurs
     */
    @Override
    public final long skip(long len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        if (hasSkipRecorder()) {
            return skipWithRecording(len);
        }
        return doSkip(len);
    }

    /**
     * Reads and returns the next specified length of data chunk available immediately, recording the returned data if
     * a recorder requests it.
     *
     * @param len the specified length to read, must {@code >= 0}
     * @return the next data chunk
     * @throws IllegalArgumentException if the specified length {@code < 0}
     * @throws IORuntimeException       if an I/O error occurs
     */
    @Override
    public final @Nonnull ByteChunk readAvailable(int len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        ByteChunk chunk = doReadAvailable(len);
        recordRead(chunk.data());
        return chunk;
    }

    /**
     * Reads and returns the next available data chunk, recording the returned data if a recorder requests it.
     *
     * @return the next available data chunk
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public final @Nonnull ByteChunk readAvailable() throws IORuntimeException {
        ByteChunk chunk = doReadAvailable();
        recordRead(chunk.data());
        return chunk;
    }

    /**
     * Creates and binds a new recorder to this reader.
     *
     * @return a new recorder bound to this reader
     */
    @Override
    public final @Nonnull ByteRecorder record() {
        Recorder recorder = new Recorder(this);
        recorders.add(recorder);
        return recorder;
    }

    /**
     * Returns an unmodifiable snapshot of the recorders currently bound to this reader.
     *
     * @return an unmodifiable snapshot of the recorders currently bound to this reader
     */
    @Override
    public final @Nonnull @Unmodifiable List<@Nonnull ByteRecorder> recorders() {
        return Collections.unmodifiableList(new ArrayList<>(recorders));
    }

    /**
     * Closes the data source through {@link #doClose()} and detaches all recorders bound to this reader. The recorders
     * are detached even if {@link #doClose()} throws an exception.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public final void close() throws IORuntimeException {
        try {
            doClose();
        } finally {
            closeRecorders();
        }
    }

    private void recordRead(@Nonnull ByteBuffer data) {
        if (recorders.isEmpty() || !data.hasRemaining()) {
            return;
        }
        for (Recorder recorder : recorders) {
            recorder.recordRead(data);
        }
    }

    private boolean hasSkipRecorder() {
        for (Recorder recorder : recorders) {
            if (recorder.shouldRecordSkip()) {
                return true;
            }
        }
        return false;
    }

    private long skipWithRecording(long len) {
        long total = 0;
        while (total < len) {
            int request = (int) Math.min(bufferSize(), len - total);
            ByteChunk chunk = doRead(request);
            ByteBuffer data = chunk.data();
            int count = data.remaining();
            if (count > 0) {
                recordSkip(data);
                total += count;
            }
            if (chunk.end()) {
                break;
            }
        }
        return total;
    }

    private void recordSkip(@Nonnull ByteBuffer data) {
        for (Recorder recorder : recorders) {
            recorder.recordSkip(data);
        }
    }

    private void closeRecorders() {
        if (recorders.isEmpty()) {
            return;
        }
        List<Recorder> snapshot = new ArrayList<>(recorders);
        recorders.clear();
        for (Recorder recorder : snapshot) {
            recorder.detach();
        }
    }

    private void removeRecorder(@Nonnull Recorder recorder) {
        recorders.remove(recorder);
    }

    /**
     * Reads and returns the next specified length of data chunk. This method is the core operation behind
     * {@link #read(int)} and is called only with a non-negative length.
     *
     * @param len the specified length to read, always {@code >= 0}
     * @return the next data chunk
     * @throws IORuntimeException if an I/O error occurs
     */
    protected abstract @Nonnull ByteChunk doRead(int len) throws IORuntimeException;

    /**
     * Reads all remaining data and returns it as a buffer. This method is the core operation behind {@link #readAll()}.
     *
     * @return all remaining data as a buffer, or {@code null} if no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    protected abstract @Nullable ByteBuffer doReadAll() throws IORuntimeException;

    /**
     * Skips the next specified length of data chunk without recording it. This method is the core operation behind
     * {@link #skip(long)} when no bound recorder records skipped data, and is called only with a positive length.
     *
     * @param len the specified length to skip, always {@code > 0}
     * @return the actual skipped length
     * @throws IORuntimeException if an I/O error occurs
     */
    protected abstract long doSkip(long len) throws IORuntimeException;

    /**
     * Reads and returns the next specified length of data chunk available immediately. This method is the core
     * operation behind {@link #readAvailable(int)} and is called only with a non-negative length.
     *
     * @param len the specified length to read, always {@code >= 0}
     * @return the next data chunk
     * @throws IORuntimeException if an I/O error occurs
     */
    protected abstract @Nonnull ByteChunk doReadAvailable(int len) throws IORuntimeException;

    /**
     * Reads and returns the next available data chunk. This method is the core operation behind
     * {@link #readAvailable()}.
     *
     * @return the next available data chunk
     * @throws IORuntimeException if an I/O error occurs
     */
    protected abstract @Nonnull ByteChunk doReadAvailable() throws IORuntimeException;

    /**
     * Closes the data source. This method is the core operation behind {@link #close()}.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    protected abstract void doClose() throws IORuntimeException;

    /**
     * Returns a new {@link ByteReader} limited to the specified limit.
     *
     * @param limit the specified limit, must {@code >= 0}
     * @return a new {@link ByteReader} limited to the specified limit
     * @throws IllegalArgumentException if the limit is negative
     */
    @Override
    public @Nonnull ByteReader limited(long limit) throws IllegalArgumentException {
        return ByteReaderBack.limited(this, limit);
    }

    /**
     * Reads data from this reader into the specified output stream, and returns the actual number of bytes read.
     *
     * @param dst the specified output stream
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long readTo(@Nonnull OutputStream dst) throws IORuntimeException {
        return readTo(dst, Long.MAX_VALUE);
    }

    /**
     * Reads data up to the specified length from this reader into the specified output stream, and returns the
     * actual number of bytes read.
     *
     * @param dst the specified output stream
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long readTo(@Nonnull OutputStream dst, long len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        long total = 0;
        while (total < len) {
            int request = (int) Math.min(bufferSize(), len - total);
            ByteChunk chunk = read(request);
            ByteBuffer data = chunk.data();
            if (data.hasRemaining()) {
                total += BufferKit.readTo(data, dst);
            }
            if (chunk.end()) {
                break;
            }
        }
        return total == 0 ? -1 : total;
    }

    /**
     * Reads data from this reader into the specified writable byte channel, and returns the actual number of bytes
     * read.
     *
     * @param dst the specified writable byte channel
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long readTo(@Nonnull WritableByteChannel dst) throws IORuntimeException {
        return readTo(dst, Long.MAX_VALUE);
    }

    /**
     * Reads data up to the specified length from this reader into the specified writable byte channel, and returns
     * the actual number of bytes read.
     *
     * @param dst the specified writable byte channel
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long readTo(
        @Nonnull WritableByteChannel dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        long total = 0;
        while (total < len) {
            int request = (int) Math.min(bufferSize(), len - total);
            ByteChunk chunk = read(request);
            ByteBuffer data = chunk.data();
            if (data.hasRemaining()) {
                total += BufferKit.readTo(data, dst);
            }
            if (chunk.end()) {
                break;
            }
        }
        return total == 0 ? -1 : total;
    }

    /**
     * Reads data from this reader into the specified destination array, and returns the actual number of bytes read.
     *
     * @param dst the specified destination array
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int readTo(byte @Nonnull [] dst) throws IORuntimeException {
        return readTo(dst, 0, dst.length);
    }

    /**
     * Reads data up to the specified length from this reader into the specified destination array, and returns the
     * actual number of bytes read.
     *
     * @param dst the specified destination array
     * @param off the specified offset of the destination array
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IndexOutOfBoundsException if the offset or length is out of bounds
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int readTo(byte @Nonnull [] dst, int off, int len) throws IndexOutOfBoundsException, IORuntimeException {
        IOChecker.checkOffLen(off, len, dst.length);
        if (len == 0) {
            return 0;
        }
        int total = 0;
        while (total < len) {
            int request = Math.min(bufferSize(), len - total);
            ByteChunk chunk = read(request);
            ByteBuffer data = chunk.data();
            int readSize = data.remaining();
            data.get(dst, off + total, readSize);
            total += readSize;
            if (chunk.end()) {
                break;
            }
        }
        return total == 0 ? -1 : total;
    }

    /**
     * Reads data from this reader into the specified destination buffer, and returns the actual number of bytes
     * read.
     *
     * @param dst the specified destination buffer, must be writable
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int readTo(@Nonnull ByteBuffer dst) throws IORuntimeException {
        if (!dst.hasRemaining()) {
            return 0;
        }
        return readTo(dst, dst.remaining());
    }

    /**
     * Reads data up to the specified length from this reader into the specified destination buffer, and returns the
     * actual number of bytes read.
     *
     * @param dst the specified destination buffer, must be writable
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int readTo(@Nonnull ByteBuffer dst, int len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        if (!dst.hasRemaining()) {
            return 0;
        }
        int limit = Math.min(len, dst.remaining());
        int total = 0;
        while (total < limit) {
            int request = Math.min(bufferSize(), limit - total);
            ByteChunk chunk = read(request);
            ByteBuffer data = chunk.data();
            total += data.remaining();
            try {
                dst.put(data);
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
            if (chunk.end()) {
                break;
            }
        }
        return total == 0 ? -1 : total;
    }

    /**
     * Reads available data from this reader into the specified output stream, and returns the actual number of bytes
     * read.
     *
     * @param dst the specified output stream
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long availableTo(@Nonnull OutputStream dst) throws IORuntimeException {
        return availableTo(dst, Long.MAX_VALUE);
    }

    /**
     * Reads available data up to the specified length from this reader into the specified output stream, and returns
     * the actual number of bytes read.
     *
     * @param dst the specified output stream
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long availableTo(@Nonnull OutputStream dst, long len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        long total = 0;
        while (total < len) {
            int request = (int) Math.min(bufferSize(), len - total);
            ByteChunk chunk = readAvailable(request);
            ByteBuffer data = chunk.data();
            int readSize = data.remaining();
            if (readSize == 0) {
                if (chunk.end()) {
                    return total == 0 ? -1 : total;
                }
                return total;
            }
            BufferKit.readTo(data, dst);
            total += readSize;
            if (chunk.end()) {
                return total;
            }
        }
        return total;
    }

    /**
     * Reads available data from this reader into the specified writable byte channel, and returns the actual number
     * of bytes read.
     *
     * @param dst the specified writable byte channel
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long availableTo(@Nonnull WritableByteChannel dst) throws IORuntimeException {
        return availableTo(dst, Long.MAX_VALUE);
    }

    /**
     * Reads available data up to the specified length from this reader into the specified writable byte channel, and
     * returns the actual number of bytes read.
     *
     * @param dst the specified writable byte channel
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long availableTo(
        @Nonnull WritableByteChannel dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        long total = 0;
        while (total < len) {
            int request = (int) Math.min(bufferSize(), len - total);
            ByteChunk chunk = readAvailable(request);
            ByteBuffer data = chunk.data();
            int readSize = data.remaining();
            if (readSize == 0) {
                if (chunk.end()) {
                    return total == 0 ? -1 : total;
                }
                return total;
            }
            BufferKit.readTo(data, dst);
            total += readSize;
            if (chunk.end()) {
                return total;
            }
        }
        return total;
    }

    /**
     * Reads available data from this reader into the specified destination array, and returns the actual number of
     * bytes read.
     *
     * @param dst the specified destination array
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int availableTo(byte @Nonnull [] dst) throws IORuntimeException {
        return availableTo(dst, 0, dst.length);
    }

    /**
     * Reads available data up to the specified length from this reader into the specified destination array, and
     * returns the actual number of bytes read.
     *
     * @param dst the specified destination array
     * @param off the specified offset of the destination array
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IndexOutOfBoundsException if the offset or length is out of bounds
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int availableTo(
        byte @Nonnull [] dst, int off, int len
    ) throws IndexOutOfBoundsException, IORuntimeException {
        IOChecker.checkOffLen(off, len, dst.length);
        if (len == 0) {
            return 0;
        }
        int total = 0;
        while (total < len) {
            int request = Math.min(bufferSize(), len - total);
            ByteChunk chunk = readAvailable(request);
            ByteBuffer data = chunk.data();
            int readSize = data.remaining();
            if (readSize == 0) {
                if (chunk.end()) {
                    return total == 0 ? -1 : total;
                }
                return total;
            }
            data.get(dst, off + total, readSize);
            total += readSize;
            if (chunk.end()) {
                return total;
            }
        }
        return total;
    }

    /**
     * Reads available data from this reader into the specified destination buffer, and returns the actual number of
     * bytes read.
     *
     * @param dst the specified destination buffer, must be writable
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int availableTo(@Nonnull ByteBuffer dst) throws IORuntimeException {
        if (!dst.hasRemaining()) {
            return 0;
        }
        return availableTo(dst, dst.remaining());
    }

    /**
     * Reads available data up to the specified length from this reader into the specified destination buffer, and
     * returns the actual number of bytes read.
     *
     * @param dst the specified destination buffer, must be writable
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int availableTo(@Nonnull ByteBuffer dst, int len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        if (!dst.hasRemaining()) {
            return 0;
        }
        int limit = Math.min(len, dst.remaining());
        int total = 0;
        while (total < limit) {
            int request = Math.min(bufferSize(), limit - total);
            ByteChunk chunk = readAvailable(request);
            ByteBuffer data = chunk.data();
            int readSize = data.remaining();
            if (readSize == 0) {
                if (chunk.end()) {
                    return total == 0 ? -1 : total;
                }
                return total;
            }
            try {
                dst.put(data);
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
            total += readSize;
            if (chunk.end()) {
                return total;
            }
        }
        return total;
    }

    private static final class Recorder implements ByteRecorder {

        private @Nullable AbstractByteReader owner;
        private final @Nonnull BytesBuilder builder = new BytesBuilder();
        private boolean recording = true;
        private boolean readRecording = true;
        private boolean skipRecording = false;

        private Recorder(@Nonnull AbstractByteReader owner) {
            this.owner = owner;
        }

        @Override
        public @Nonnull ByteRecorder recording(boolean enabled) {
            recording = enabled;
            return this;
        }

        @Override
        public @Nonnull ByteRecorder readRecording(boolean enabled) {
            readRecording = enabled;
            return this;
        }

        @Override
        public @Nonnull ByteRecorder skipRecording(boolean enabled) {
            skipRecording = enabled;
            return this;
        }

        @Override
        public boolean recording() {
            return recording;
        }

        @Override
        public boolean readRecording() {
            return readRecording;
        }

        @Override
        public boolean skipRecording() {
            return skipRecording;
        }

        @Override
        public int length() {
            return builder.length();
        }

        @Override
        public byte @Nonnull [] toByteArray() {
            return builder.toByteArray();
        }

        @Override
        public @Nonnull ByteBuffer toByteBuffer() {
            return builder.toByteBuffer();
        }

        @Override
        public void close() throws IORuntimeException {
            if (owner != null) {
                AbstractByteReader reader = owner;
                owner = null;
                reader.removeRecorder(this);
            }
        }

        private boolean shouldRecordSkip() {
            return recording && skipRecording;
        }

        private void recordRead(@Nonnull ByteBuffer data) {
            if (!recording || !readRecording) {
                return;
            }
            BufferKit.readTo(data.duplicate(), builder);
        }

        private void recordSkip(@Nonnull ByteBuffer data) {
            if (!recording || !skipRecording) {
                return;
            }
            BufferKit.readTo(data.duplicate(), builder);
        }

        private void detach() {
            owner = null;
        }
    }
}
